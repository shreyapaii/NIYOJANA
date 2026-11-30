package com.niyojana.config;

import com.niyojana.security.tenant.TenantAwareTaskDecorator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Engine 2 (Web Interaction & Security) + Engine 3 (Scheduling Execution & Resource Coordination)
 * 
 * Asynchronous Task Execution Configuration.
 * 
 * Configures the primary ThreadPoolTaskExecutor with:
 * 1. Bounded thread pool sizing and queue capacity.
 * 2. TenantAwareTaskDecorator for propagation of TenantContext and SecurityContext to worker threads.
 * 3. Prevention of ThreadLocal context leakage across pooled thread reuse.
 * 4. Graceful shutdown on JVM termination.
 */
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    private static final Logger log = LoggerFactory.getLogger(AsyncConfig.class);

    private final TenantAwareTaskDecorator taskDecorator;
    private final int corePoolSize;
    private final int maxPoolSize;
    private final int queueCapacity;
    private final String threadNamePrefix;

    public AsyncConfig(
            TenantAwareTaskDecorator taskDecorator,
            @Value("${app.async.core-pool-size:4}") int corePoolSize,
            @Value("${app.async.max-pool-size:16}") int maxPoolSize,
            @Value("${app.async.queue-capacity:100}") int queueCapacity,
            @Value("${app.async.thread-name-prefix:niyojana-async-}") String threadNamePrefix) {
        this.taskDecorator = taskDecorator;
        this.corePoolSize = Math.max(1, corePoolSize);
        this.maxPoolSize = Math.max(this.corePoolSize, maxPoolSize);
        this.queueCapacity = Math.max(0, queueCapacity);
        this.threadNamePrefix = threadNamePrefix != null ? threadNamePrefix : "niyojana-async-";
    }

    @Bean(name = {"taskExecutor", "applicationTaskExecutor"})
    @Primary
    @Override
    public ThreadPoolTaskExecutor getAsyncExecutor() {
        log.info("Initializing ThreadPoolTaskExecutor with TenantAwareTaskDecorator [corePoolSize={}, maxPoolSize={}, queueCapacity={}]",
                corePoolSize, maxPoolSize, queueCapacity);
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.setTaskDecorator(taskDecorator);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (throwable, method, params) ->
                log.error("Unhandled exception in async method '{}': {}", method.getName(), throwable.getMessage(), throwable);
    }
}
