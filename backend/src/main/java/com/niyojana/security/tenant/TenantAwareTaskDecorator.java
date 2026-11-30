package com.niyojana.security.tenant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskDecorator;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

/**
 * Engine 2 (Web Interaction & Security) + Engine 3 (Scheduling Execution & Resource Coordination)
 * 
 * TenantAwareTaskDecorator propagates authenticated TenantContext and Spring SecurityContext
 * across thread boundaries into asynchronous worker threads (e.g., ThreadPoolTaskExecutor,
 * CompletableFuture, ForkJoinPool, or custom thread pools).
 * 
 * Core Guarantees:
 * 1. Context Propagation:
 *    Captures the calling thread's TenantContext and SecurityContext at task submission time
 *    and establishes them in the worker thread before execution.
 * 2. Leakage Prevention Across Reused Pooled Threads:
 *    In thread pool architectures where worker threads are long-lived and reused across many requests,
 *    uncleaned ThreadLocals represent a major security risk (cross-tenant leakage).
 *    This decorator guarantees that the worker thread's previous context is restored or cleared in a
 *    mandatory finally block, even if the task terminates abnormally with an unchecked exception or error.
 * 3. Clean Slate for System / Background Tasks:
 *    If a task is submitted from a thread without TenantContext or SecurityContext (e.g. background
 *    timers, scheduled cron jobs, system initializers), the decorator explicitly clears any stale
 *    ThreadLocal state on the worker thread before execution, guaranteeing a clean slate.
 * 4. Nested Invocation Support:
 *    Properly handles nested task decoration by restoring the outer worker thread's previous context
 *    upon completion.
 */
@Component
public class TenantAwareTaskDecorator implements TaskDecorator {

    private static final Logger log = LoggerFactory.getLogger(TenantAwareTaskDecorator.class);

    /**
     * Tracks the decoration nesting depth on the current executing worker thread.
     * depth == 0 indicates an outermost task (dispatched from the thread pool).
     * depth > 0 indicates a nested task execution within an active outer task on the same thread.
     */
    private static final ThreadLocal<Integer> EXECUTION_DEPTH = ThreadLocal.withInitial(() -> 0);

    @FunctionalInterface
    private interface TaskAction<V> {
        V execute() throws Exception;
    }

    @Override
    public Runnable decorate(Runnable runnable) {
        Objects.requireNonNull(runnable, "runnable must not be null");

        // 1. Capture calling/submitting thread's contexts
        TenantContext parentTenantContext = TenantContextHolder.getContext();
        SecurityContext parentSecurityContext = SecurityContextHolder.getContext();
        SecurityContext clonedSecurityContext = cloneSecurityContext(parentSecurityContext);

        // 2. Return wrapped Runnable to be executed on the worker thread
        return () -> {
            try {
                executeWithContext(parentTenantContext, clonedSecurityContext, () -> {
                    runnable.run();
                    return null;
                });
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
    }

    /**
     * Decorates a Callable with TenantContext and SecurityContext propagation and guaranteed cleanup.
     */
    public <V> Callable<V> decorateCallable(Callable<V> callable) {
        Objects.requireNonNull(callable, "callable must not be null");

        TenantContext parentTenantContext = TenantContextHolder.getContext();
        SecurityContext parentSecurityContext = SecurityContextHolder.getContext();
        SecurityContext clonedSecurityContext = cloneSecurityContext(parentSecurityContext);

        return () -> executeWithContext(parentTenantContext, clonedSecurityContext, callable::call);
    }

    /**
     * Decorates a Supplier with TenantContext and SecurityContext propagation and guaranteed cleanup.
     * Useful for CompletableFuture.supplyAsync() execution pipelines.
     */
    public <T> Supplier<T> decorateSupplier(Supplier<T> supplier) {
        Objects.requireNonNull(supplier, "supplier must not be null");

        TenantContext parentTenantContext = TenantContextHolder.getContext();
        SecurityContext parentSecurityContext = SecurityContextHolder.getContext();
        SecurityContext clonedSecurityContext = cloneSecurityContext(parentSecurityContext);

        return () -> {
            try {
                return executeWithContext(parentTenantContext, clonedSecurityContext, supplier::get);
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
    }

    /**
     * Executes the task action with appropriate context propagation, isolation, and guaranteed cleanup.
     * 
     * Invariants:
     * 1. Outermost Task (depth == 0):
     *    Any pre-existing context on the pooled worker thread is treated as stale unmanaged state.
     *    The worker thread is assigned the parent context (or wiped clean if parent had none).
     *    Upon completion, the worker thread is UNCONDITIONALLY PURGED (both TenantContext and SecurityContext
     *    are cleared, and EXECUTION_DEPTH is removed). Stale pre-task state is NEVER restored onto the thread.
     * 2. Nested Task (depth > 0):
     *    Executes within an active outer task on the same thread. The enclosing outer task's context
     *    is recorded and restored upon completion of the nested task.
     * 3. Throwable Safety:
     *    The finally block executes unconditionally for normal returns, RuntimeExceptions, checked Exceptions,
     *    and Errors (e.g. AssertionError, OutOfMemoryError).
     */
    private <V> V executeWithContext(
            TenantContext parentTenantContext,
            SecurityContext clonedSecurityContext,
            TaskAction<V> action) throws Exception {

        int depth = EXECUTION_DEPTH.get();
        boolean isNested = depth > 0;

        // Only capture previous context for restoration if genuinely nested inside an active task
        TenantContext previousTenantContext = isNested ? TenantContextHolder.getContext() : null;
        SecurityContext previousSecurityContext = isNested ? SecurityContextHolder.getContext() : null;

        EXECUTION_DEPTH.set(depth + 1);
        try {
            // Apply submitting thread's context, or clear to guarantee a clean slate
            if (parentTenantContext != null) {
                TenantContextHolder.setContext(parentTenantContext);
            } else {
                TenantContextHolder.clearContext();
            }

            if (clonedSecurityContext != null) {
                SecurityContextHolder.setContext(clonedSecurityContext);
            } else {
                SecurityContextHolder.clearContext();
            }

            return action.execute();

        } finally {
            int currentDepth = EXECUTION_DEPTH.get() - 1;
            if (currentDepth <= 0) {
                // Outermost task finished: unconditionally purge pooled worker thread
                EXECUTION_DEPTH.remove();
                TenantContextHolder.clearContext();
                SecurityContextHolder.clearContext();
            } else {
                // Nested task finished: restore active outer task's context
                EXECUTION_DEPTH.set(currentDepth);
                if (previousTenantContext != null) {
                    TenantContextHolder.setContext(previousTenantContext);
                } else {
                    TenantContextHolder.clearContext();
                }

                if (previousSecurityContext != null) {
                    SecurityContextHolder.setContext(previousSecurityContext);
                } else {
                    SecurityContextHolder.clearContext();
                }
            }
        }
    }

    /**
     * Clones SecurityContext to avoid concurrent mutation across worker threads.
     */
    private SecurityContext cloneSecurityContext(SecurityContext original) {
        if (original == null || original.getAuthentication() == null) {
            return null;
        }
        SecurityContext clone = SecurityContextHolder.createEmptyContext();
        clone.setAuthentication(original.getAuthentication());
        return clone;
    }
}
