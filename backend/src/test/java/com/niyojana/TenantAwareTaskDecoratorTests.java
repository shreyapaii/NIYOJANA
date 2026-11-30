package com.niyojana;

import com.niyojana.config.AsyncConfig;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.security.principal.AuthenticatedUser;
import com.niyojana.security.tenant.TenantAwareTaskDecorator;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Stage 4.4 TenantAwareTaskDecorator & Async Concurrency Tests
 * 
 * Verifies:
 * 1. Safe propagation of TenantContext and SecurityContext to asynchronous worker threads.
 * 2. Complete ThreadLocal cleanup in finally blocks.
 * 3. Prevention of context leakage across pooled thread reuse.
 * 4. Clean slate execution when submitted without context.
 * 5. Robust cleanup on task execution exceptions.
 * 6. High-concurrency multi-tenant isolation across shared thread pools.
 * 7. Support for Runnable, Callable, and Supplier (CompletableFuture).
 * 8. Super Admin targeting propagation.
 * 9. Integration with ThreadPoolTaskExecutor and AsyncConfig.
 */
class TenantAwareTaskDecoratorTests {

    private TenantAwareTaskDecorator decorator;

    @BeforeEach
    void setUp() {
        TenantContextHolder.clearContext();
        SecurityContextHolder.clearContext();
        decorator = new TenantAwareTaskDecorator();
    }

    @AfterEach
    void tearDown() {
        TenantContextHolder.clearContext();
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("1. Basic Propagation: TenantContext and SecurityContext are safely propagated to async thread")
    void testBasicContextPropagation() throws Exception {
        // Set calling thread context
        TenantContext callingTenant = TenantContext.of("INST_CSE", "usr_1001", "prof_aditya", UserRole.TEACHER);
        TenantContextHolder.setContext(callingTenant);

        AuthenticatedUser principal = new AuthenticatedUser("usr_1001", "prof_aditya", "aditya@cse.inst.edu",
                UserRole.TEACHER, "INST_CSE", "STAMP_123");
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContext secCtx = SecurityContextHolder.createEmptyContext();
        secCtx.setAuthentication(auth);
        SecurityContextHolder.setContext(secCtx);

        AtomicReference<TenantContext> capturedTenant = new AtomicReference<>();
        AtomicReference<SecurityContext> capturedSec = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        Runnable decorated = decorator.decorate(() -> {
            capturedTenant.set(TenantContextHolder.getContext());
            capturedSec.set(SecurityContextHolder.getContext());
            latch.countDown();
        });

        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            executor.submit(decorated);
            assertTrue(latch.await(3, TimeUnit.SECONDS));

            // Verify worker thread saw matching tenant context
            assertNotNull(capturedTenant.get());
            assertEquals("INST_CSE", capturedTenant.get().institutionId());
            assertEquals("usr_1001", capturedTenant.get().userId());
            assertEquals("prof_aditya", capturedTenant.get().username());
            assertEquals(UserRole.TEACHER, capturedTenant.get().role());
            assertEquals("INST_CSE", capturedTenant.get().getActiveTenantId());

            // Verify worker thread saw matching security context
            assertNotNull(capturedSec.get());
            assertNotNull(capturedSec.get().getAuthentication());
            assertTrue(capturedSec.get().getAuthentication().getPrincipal() instanceof AuthenticatedUser);
            AuthenticatedUser workerPrincipal = (AuthenticatedUser) capturedSec.get().getAuthentication().getPrincipal();
            assertEquals("usr_1001", workerPrincipal.getId());
            assertEquals("INST_CSE", workerPrincipal.getInstitutionId());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("2. Guaranteed Cleanup: Worker thread is completely cleared after task execution finishes")
    void testGuaranteedCleanupAfterExecution() throws Exception {
        TenantContext callingTenant = TenantContext.of("INST_CSE", "usr_1001", "prof_aditya", UserRole.TEACHER);
        TenantContextHolder.setContext(callingTenant);

        ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();
        try {
            // Run task 1 with context
            Runnable decoratedTask = decorator.decorate(() -> {
                assertNotNull(TenantContextHolder.getContext());
            });
            singleThreadExecutor.submit(decoratedTask).get(3, TimeUnit.SECONDS);

            // Run task 2 directly on the same worker thread WITHOUT decorator to verify thread state
            AtomicReference<TenantContext> threadResidualTenant = new AtomicReference<>();
            AtomicReference<SecurityContext> threadResidualSec = new AtomicReference<>();

            singleThreadExecutor.submit(() -> {
                threadResidualTenant.set(TenantContextHolder.getContext());
                threadResidualSec.set(SecurityContextHolder.getContext());
            }).get(3, TimeUnit.SECONDS);

            // Must be completely null (no ThreadLocal leakage)
            assertNull(threadResidualTenant.get(), "ThreadLocal TenantContext must be null after task completion");
            assertNull(threadResidualSec.get().getAuthentication(), "SecurityContext Authentication must be null after task completion");
        } finally {
            singleThreadExecutor.shutdownNow();
        }
    }

    @Test
    @DisplayName("3. Pooled Thread Reuse: Contexts do not leak across sequential tasks on the same worker thread")
    void testThreadReuseLeakagePrevention() throws Exception {
        ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();
        try {
            // Task A: Submitted by Tenant Alpha
            TenantContext tenantAlpha = TenantContext.of("INST_ALPHA", "usr_alpha", "alpha_user", UserRole.TEACHER);
            TenantContextHolder.setContext(tenantAlpha);

            AtomicReference<String> taskATenantId = new AtomicReference<>();
            Runnable taskA = decorator.decorate(() -> {
                taskATenantId.set(TenantContextHolder.getActiveTenantId());
            });
            singleThreadExecutor.submit(taskA).get(3, TimeUnit.SECONDS);
            assertEquals("INST_ALPHA", taskATenantId.get());

            // Task B: Submitted from a thread with NO tenant context (e.g. system background thread)
            TenantContextHolder.clearContext();
            SecurityContextHolder.clearContext();

            AtomicReference<TenantContext> taskBTenant = new AtomicReference<>();
            Runnable taskB = decorator.decorate(() -> {
                taskBTenant.set(TenantContextHolder.getContext());
            });
            singleThreadExecutor.submit(taskB).get(3, TimeUnit.SECONDS);
            assertNull(taskBTenant.get(), "Task B must not inherit Tenant Alpha from the reused thread");

            // Task C: Submitted by Tenant Beta
            TenantContext tenantBeta = TenantContext.of("INST_BETA", "usr_beta", "beta_user", UserRole.STUDENT);
            TenantContextHolder.setContext(tenantBeta);

            AtomicReference<String> taskCTenantId = new AtomicReference<>();
            Runnable taskC = decorator.decorate(() -> {
                taskCTenantId.set(TenantContextHolder.getActiveTenantId());
            });
            singleThreadExecutor.submit(taskC).get(3, TimeUnit.SECONDS);
            assertEquals("INST_BETA", taskCTenantId.get());

            // Verify clean state on thread after Task C
            singleThreadExecutor.submit(() -> {
                assertNull(TenantContextHolder.getContext(), "ThreadLocal must be clear after Task C");
            }).get(3, TimeUnit.SECONDS);

        } finally {
            singleThreadExecutor.shutdownNow();
        }
    }

    @Test
    @DisplayName("4. Exception Safety: ThreadLocal is cleaned up in finally block even when task throws exception")
    void testCleanupOnUnhandledException() throws Exception {
        ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();
        try {
            TenantContext tenant = TenantContext.of("INST_CSE", "usr_error", "err_user", UserRole.TEACHER);
            TenantContextHolder.setContext(tenant);

            Runnable throwingTask = decorator.decorate(() -> {
                assertNotNull(TenantContextHolder.getContext());
                throw new IllegalStateException("Simulated processing failure in async worker");
            });

            Future<?> future = singleThreadExecutor.submit(throwingTask);
            ExecutionException ex = assertThrows(ExecutionException.class, () -> future.get(3, TimeUnit.SECONDS));
            assertTrue(ex.getCause() instanceof IllegalStateException);

            // Verify that despite the exception, the worker thread was cleanly purged
            AtomicReference<TenantContext> postErrorTenant = new AtomicReference<>();
            singleThreadExecutor.submit(() -> {
                postErrorTenant.set(TenantContextHolder.getContext());
            }).get(3, TimeUnit.SECONDS);

            assertNull(postErrorTenant.get(), "ThreadLocal must be null even after an unhandled exception in worker");
        } finally {
            singleThreadExecutor.shutdownNow();
        }
    }

    @Test
    @DisplayName("5. High Concurrency: 30 concurrent tasks across shared thread pool maintain strict multi-tenant isolation")
    void testHighConcurrencyCrossTenantIsolation() throws Exception {
        int taskCount = 30;
        ExecutorService sharedPool = Executors.newFixedThreadPool(4);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate = new CountDownLatch(taskCount);
        List<Future<Boolean>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < taskCount; i++) {
                final String instId = "INST_" + (i % 5);
                final String userId = "usr_" + i;
                final UserRole role = (i % 2 == 0) ? UserRole.TEACHER : UserRole.STUDENT;

                // Simulate submitting from thread with tenant context
                TenantContext currentTenant = TenantContext.of(instId, userId, "user_" + i, role);
                TenantContextHolder.setContext(currentTenant);

                Callable<Boolean> task = decorator.decorateCallable(() -> {
                    startGate.await(5, TimeUnit.SECONDS);

                    TenantContext active = TenantContextHolder.getContext();
                    if (active == null) {
                        return false;
                    }

                    boolean matches = instId.equals(active.institutionId()) &&
                                      userId.equals(active.userId()) &&
                                      role.equals(active.role());

                    // Simulate slight processing work
                    Thread.sleep(10);
                    return matches;
                });

                futures.add(sharedPool.submit(task));
            }

            // Release all tasks concurrently
            startGate.countDown();

            for (Future<Boolean> future : futures) {
                assertTrue(future.get(10, TimeUnit.SECONDS), "Every task must strictly see its own tenant context");
            }
        } finally {
            sharedPool.shutdownNow();
        }
    }

    @Test
    @DisplayName("6. Super Admin Targeting: Targeted tenant context is preserved across async boundary")
    void testSuperAdminTargetingPropagation() throws Exception {
        TenantContext superAdminTargeted = TenantContext.of("GLOBAL", "usr_admin", "super_admin",
                UserRole.SUPER_ADMIN, "INST_TARGETED_CSE");
        TenantContextHolder.setContext(superAdminTargeted);

        AtomicReference<TenantContext> workerTenant = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        Runnable task = decorator.decorate(() -> {
            workerTenant.set(TenantContextHolder.getContext());
            latch.countDown();
        });

        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            executor.submit(task);
            assertTrue(latch.await(3, TimeUnit.SECONDS));

            TenantContext ctx = workerTenant.get();
            assertNotNull(ctx);
            assertEquals("GLOBAL", ctx.institutionId());
            assertEquals("INST_TARGETED_CSE", ctx.targetInstitutionId());
            assertEquals("INST_TARGETED_CSE", ctx.getActiveTenantId());
            assertTrue(ctx.isTargeted());
            assertTrue(ctx.canAccessInstitution("INST_TARGETED_CSE"));
            assertFalse(ctx.canAccessInstitution("INST_OTHER"));
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("7. CompletableFuture & Supplier: Decorates Supplier and propagates context into async pipeline")
    void testCompletableFutureSupplierPropagation() throws Exception {
        TenantContext tenant = TenantContext.of("INST_CSE", "usr_aditya", "prof_aditya", UserRole.TEACHER);
        TenantContextHolder.setContext(tenant);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<String> future = CompletableFuture.supplyAsync(
                    decorator.decorateSupplier(() -> {
                        TenantContext ctx = TenantContextHolder.requireContext();
                        return "PROCESSED_FOR_" + ctx.getActiveTenantId();
                    }),
                    executor
            );

            String result = future.get(3, TimeUnit.SECONDS);
            assertEquals("PROCESSED_FOR_INST_CSE", result);

            // Calling thread still retains its context
            assertEquals("INST_CSE", TenantContextHolder.getActiveTenantId());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("8. Nested Task Propagation: Outer and inner decorated tasks cleanly restore respective contexts")
    void testNestedTaskPropagation() throws Exception {
        TenantContext outerTenant = TenantContext.of("INST_OUTER", "usr_outer", "outer_user", UserRole.TEACHER);
        TenantContextHolder.setContext(outerTenant);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            AtomicReference<String> outerObserved = new AtomicReference<>();
            AtomicReference<String> innerObserved = new AtomicReference<>();

            Runnable outerTask = decorator.decorate(() -> {
                outerObserved.set(TenantContextHolder.getActiveTenantId());

                // Set different context and spawn inner task
                TenantContext innerTenant = TenantContext.of("INST_INNER", "usr_inner", "inner_user", UserRole.STUDENT);
                TenantContextHolder.setContext(innerTenant);

                Runnable innerTask = decorator.decorate(() -> {
                    innerObserved.set(TenantContextHolder.getActiveTenantId());
                });

                try {
                    executor.submit(innerTask).get(3, TimeUnit.SECONDS);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            executor.submit(outerTask).get(3, TimeUnit.SECONDS);

            assertEquals("INST_OUTER", outerObserved.get());
            assertEquals("INST_INNER", innerObserved.get());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("9. Null Defense: Decorator methods reject null tasks with NullPointerException")
    void testNullDefense() {
        assertThrows(NullPointerException.class, () -> decorator.decorate((Runnable) null));
        assertThrows(NullPointerException.class, () -> decorator.decorateCallable((Callable<Object>) null));
        assertThrows(NullPointerException.class, () -> decorator.decorateSupplier(null));
    }

    @Test
    @DisplayName("10. ThreadPoolTaskExecutor Integration: AsyncConfig initializes executor with TenantAwareTaskDecorator")
    void testThreadPoolTaskExecutorIntegration() throws Exception {
        AsyncConfig asyncConfig = new AsyncConfig(decorator, 2, 4, 10, "test-async-");
        ThreadPoolTaskExecutor taskExecutor = (ThreadPoolTaskExecutor) asyncConfig.getAsyncExecutor();

        try {
            TenantContext tenant = TenantContext.of("INST_ASYNC", "usr_async", "async_user", UserRole.TEACHER);
            TenantContextHolder.setContext(tenant);

            AtomicReference<String> activeTenant = new AtomicReference<>();
            AtomicReference<String> threadName = new AtomicReference<>();
            CountDownLatch latch = new CountDownLatch(1);

            // Submit raw runnable - ThreadPoolTaskExecutor automatically applies the task decorator!
            taskExecutor.execute(() -> {
                activeTenant.set(TenantContextHolder.getActiveTenantId());
                threadName.set(Thread.currentThread().getName());
                latch.countDown();
            });

            assertTrue(latch.await(3, TimeUnit.SECONDS));
            assertEquals("INST_ASYNC", activeTenant.get());
            assertTrue(threadName.get().startsWith("test-async-"));
        } finally {
            taskExecutor.shutdown();
        }
    }

    @Test
    @DisplayName("11. Pre-Polluted Thread Defense: Stale context on reused thread is purged and NEVER restored")
    void testPrePollutedWorkerThread_StaleContextNotInheritedAndPurgedUnconditionally() throws Exception {
        ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();
        try {
            // Step 1: Pre-pollute the worker thread directly with stale context (simulating an unmanaged third-party task)
            singleThreadExecutor.submit(() -> {
                TenantContext dirtyTenant = TenantContext.of("INST_DIRTY", "usr_dirty", "dirty_user", UserRole.STUDENT);
                TenantContextHolder.setContext(dirtyTenant);

                AuthenticatedUser dirtyPrincipal = new AuthenticatedUser("usr_dirty", "dirty_user", "dirty@hack.com",
                        UserRole.STUDENT, "INST_DIRTY", "STAMP_DIRTY");
                SecurityContext dirtySec = SecurityContextHolder.createEmptyContext();
                dirtySec.setAuthentication(new UsernamePasswordAuthenticationToken(dirtyPrincipal, null, dirtyPrincipal.getAuthorities()));
                SecurityContextHolder.setContext(dirtySec);
            }).get(3, TimeUnit.SECONDS);

            // Step 2: Submit a system task from a calling thread with NO tenant context
            TenantContextHolder.clearContext();
            SecurityContextHolder.clearContext();

            AtomicReference<TenantContext> systemTaskObservedTenant = new AtomicReference<>();
            AtomicReference<SecurityContext> systemTaskObservedSec = new AtomicReference<>();

            Runnable systemTask = decorator.decorate(() -> {
                systemTaskObservedTenant.set(TenantContextHolder.getContext());
                systemTaskObservedSec.set(SecurityContextHolder.getContext());
            });

            singleThreadExecutor.submit(systemTask).get(3, TimeUnit.SECONDS);

            // Invariant: The system task must NOT have inherited the dirty/stale state
            assertNull(systemTaskObservedTenant.get(), "System task must not inherit stale context from pre-polluted thread");
            assertNull(systemTaskObservedSec.get().getAuthentication(), "System task must not inherit stale auth from pre-polluted thread");

            // Step 3: Probe the thread afterwards to verify that the dirty context was NOT restored in finally
            AtomicReference<TenantContext> postTaskResidualTenant = new AtomicReference<>();
            AtomicReference<SecurityContext> postTaskResidualSec = new AtomicReference<>();

            singleThreadExecutor.submit(() -> {
                postTaskResidualTenant.set(TenantContextHolder.getContext());
                postTaskResidualSec.set(SecurityContextHolder.getContext());
            }).get(3, TimeUnit.SECONDS);

            assertNull(postTaskResidualTenant.get(), "Stale context must NEVER be restored onto worker thread; must be null");
            assertNull(postTaskResidualSec.get().getAuthentication(), "Stale auth must NEVER be restored onto worker thread; must be null");

            // Step 4: Pre-pollute again and run a task with Tenant Gamma
            singleThreadExecutor.submit(() -> {
                TenantContext dirtyTenant = TenantContext.of("INST_DIRTY2", "usr_dirty2", "dirty_user2", UserRole.STUDENT);
                TenantContextHolder.setContext(dirtyTenant);
            }).get(3, TimeUnit.SECONDS);

            TenantContext tenantGamma = TenantContext.of("INST_GAMMA", "usr_gamma", "gamma_user", UserRole.TEACHER);
            TenantContextHolder.setContext(tenantGamma);

            AtomicReference<String> gammaTaskObserved = new AtomicReference<>();
            Runnable gammaTask = decorator.decorate(() -> {
                gammaTaskObserved.set(TenantContextHolder.getActiveTenantId());
            });

            singleThreadExecutor.submit(gammaTask).get(3, TimeUnit.SECONDS);
            assertEquals("INST_GAMMA", gammaTaskObserved.get());

            // Verify thread is 100% clean after Gamma completes
            singleThreadExecutor.submit(() -> {
                assertNull(TenantContextHolder.getContext(), "Thread must be completely clear after Gamma completes");
            }).get(3, TimeUnit.SECONDS);

        } finally {
            singleThreadExecutor.shutdownNow();
        }
    }

    @Test
    @DisplayName("12. Error Safety: java.lang.Error still triggers finally cleanup on worker thread")
    void testErrorSafety_JavaLangErrorStillTriggersCleanup() throws Exception {
        ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();
        try {
            TenantContext tenant = TenantContext.of("INST_CSE", "usr_err", "err_user", UserRole.TEACHER);
            TenantContextHolder.setContext(tenant);

            Runnable errorThrowingTask = decorator.decorate(() -> {
                assertNotNull(TenantContextHolder.getContext());
                // Throw java.lang.AssertionError (which is a java.lang.Error, not an Exception)
                throw new AssertionError("Simulated fatal Error inside async worker");
            });

            Future<?> future = singleThreadExecutor.submit(errorThrowingTask);
            ExecutionException ex = assertThrows(ExecutionException.class, () -> future.get(3, TimeUnit.SECONDS));
            assertTrue(ex.getCause() instanceof AssertionError);

            // Probe the worker thread to confirm cleanup occurred even for java.lang.Error
            AtomicReference<TenantContext> postErrorTenant = new AtomicReference<>();
            singleThreadExecutor.submit(() -> {
                postErrorTenant.set(TenantContextHolder.getContext());
            }).get(3, TimeUnit.SECONDS);

            assertNull(postErrorTenant.get(), "ThreadLocal must be null even after a java.lang.Error in worker");
        } finally {
            singleThreadExecutor.shutdownNow();
        }
    }
}
