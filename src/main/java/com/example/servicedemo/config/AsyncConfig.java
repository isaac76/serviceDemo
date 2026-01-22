package com.example.servicedemo.config;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Async Configuration for Virtual Threads (Java 21+).
 * 
 * Key Async Annotations:
 * 
 * @Configuration - Marks this as a Spring configuration class
 * 
 * @EnableAsync - Enables Spring's @Async annotation support
 *   - Allows methods annotated with @Async to run asynchronously
 *   - Required for async method execution in Spring
 * 
 * AsyncConfigurer Interface:
 *   - Provides callbacks to customize async execution
 *   - getAsyncExecutor(): Defines the executor for @Async methods
 *   - getAsyncUncaughtExceptionHandler(): Handles exceptions in async methods
 * 
 * Virtual Threads (Project Loom - Java 21+):
 *   - Lightweight threads managed by JVM, not OS
 *   - ~1KB memory per thread vs ~1MB for platform threads
 *   - Can create millions of virtual threads
 *   - Ideal for I/O-bound operations (DB calls, REST APIs, file I/O)
 *   - Virtual threads are mounted on platform "carrier" threads
 *   - When blocked on I/O, unmounted so carrier can run other virtual threads
 * 
 * Notes:
 *   - Virtual threads != async by default, need to use CompletableFuture or @Async
 *   - Virtual threads solve thread pool exhaustion problems
 *   - No complex tuning needed - create thread per task
 *   - Compatible with existing blocking code
 *   - NOT for CPU-intensive tasks (use platform threads/ForkJoinPool)
 */
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    /**
     * Configures the executor for async method execution using virtual threads.
     * 
     * Executors.newVirtualThreadPerTaskExecutor():
     *   - Creates a new virtual thread for each submitted task
     *   - No thread pool - unlimited virtual threads
     *   - Automatically managed by JVM
     *   - Virtual threads are started on-demand
     * 
     * This executor is used by:
     *   - Methods annotated with @Async
     *   - CompletableFuture.supplyAsync() when using this executor explicitly
     * 
     * @return Executor using virtual threads
     */
    @Override
    public Executor getAsyncExecutor() {
        // Java 21+ virtual thread executor
        // Creates a new virtual thread per task - no pooling needed
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    /**
     * Handles uncaught exceptions in async methods.
     * 
     * By default, exceptions in @Async methods are silently swallowed.
     * This handler logs them or performs custom error handling.
     * 
     * @return Exception handler for async methods, or null for default behavior
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        // Return null to use default handler, or implement custom handler
        return (throwable, method, params) -> {
            System.err.println("Exception in async method: " + method.getName());
            System.err.println("Exception message: " + throwable.getMessage());
            throwable.printStackTrace();
        };
    }

    /*
     * ALTERNATIVE CONFIGURATIONS (Reference):
     * 
     * Platform Thread Pool (Traditional):
     * @Bean(name = "taskExecutor")
     * public Executor taskExecutor() {
     *     ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
     *     executor.setCorePoolSize(10);
     *     executor.setMaxPoolSize(50);
     *     executor.setQueueCapacity(100);
     *     executor.setThreadNamePrefix("async-");
     *     executor.initialize();
     *     return executor;
     * }
     * 
     * ForkJoinPool (CPU-intensive):
     * return ForkJoinPool.commonPool();
     * 
     * Global Virtual Thread Toggle (application.properties):
     * spring.threads.virtual.enabled=true
     * (This enables virtual threads for ALL request handling)
     */
}
