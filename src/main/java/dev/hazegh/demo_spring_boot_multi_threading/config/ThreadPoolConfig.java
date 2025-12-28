package dev.hazegh.demo_spring_boot_multi_threading.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Configuration class for thread pools and async execution.
 * 
 * This class demonstrates best practices for configuring thread pools in Spring Boot:
 * 1. Multiple specialized thread pools for different workloads
 * 2. Configurable pool sizes via application properties
 * 3. Proper naming for thread identification
 * 4. Rejection policies for handling overload
 * 5. Java 21 Virtual Threads support
 */
@Slf4j
@Configuration
@EnableAsync
@EnableScheduling
public class ThreadPoolConfig implements AsyncConfigurer {

    @Value("${app.async.core-pool-size:5}")
    private int asyncCorePoolSize;

    @Value("${app.async.max-pool-size:10}")
    private int asyncMaxPoolSize;

    @Value("${app.async.queue-capacity:100}")
    private int asyncQueueCapacity;

    @Value("${app.custom.core-pool-size:3}")
    private int customCorePoolSize;

    @Value("${app.custom.max-pool-size:8}")
    private int customMaxPoolSize;

    @Value("${app.custom.queue-capacity:50}")
    private int customQueueCapacity;

    /**
     * Primary executor for @Async annotated methods.
     * 
     * Configuration:
     * - Core pool size: Minimum threads always alive
     * - Max pool size: Maximum threads under load
     * - Queue capacity: Tasks waiting when all threads busy
     * - Rejection policy: CallerRunsPolicy - caller thread executes when queue full
     * 
     * Best Practice: Use CallerRunsPolicy to provide backpressure
     */
    @Bean(name = "asyncExecutor")
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(asyncCorePoolSize);
        executor.setMaxPoolSize(asyncMaxPoolSize);
        executor.setQueueCapacity(asyncQueueCapacity);
        executor.setThreadNamePrefix("async-exec-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        
        log.info("Async Executor configured: core={}, max={}, queue={}", 
                asyncCorePoolSize, asyncMaxPoolSize, asyncQueueCapacity);
        
        return executor;
    }

    /**
     * Custom executor for CompletableFuture operations.
     * 
     * Demonstrates a different configuration optimized for CPU-bound tasks.
     * Smaller core pool size but can scale up when needed.
     */
    @Bean(name = "customExecutor")
    public Executor customExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(customCorePoolSize);
        executor.setMaxPoolSize(customMaxPoolSize);
        executor.setQueueCapacity(customQueueCapacity);
        executor.setThreadNamePrefix("custom-exec-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        
        log.info("Custom Executor configured: core={}, max={}, queue={}", 
                customCorePoolSize, customMaxPoolSize, customQueueCapacity);
        
        return executor;
    }

    /**
     * Executor for scheduled tasks.
     * 
     * Uses a fixed thread pool suitable for periodic background tasks.
     * Best Practice: Scheduled tasks should use a separate pool to avoid
     * interference with user-facing async operations.
     */
    @Bean(name = "scheduledExecutor")
    public Executor scheduledExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(Integer.MAX_VALUE);
        executor.setThreadNamePrefix("scheduled-");
        executor.setWaitForTasksToCompleteOnShutdown(false);
        executor.initialize();
        
        log.info("Scheduled Executor configured with fixed pool size: 5");
        
        return executor;
    }

    /**
     * Virtual Thread Executor (Java 21+).
     * 
     * Virtual threads are lightweight threads managed by the JVM.
     * Perfect for I/O-bound tasks with thousands of concurrent operations.
     * 
     * Key benefits:
     * - Minimal memory footprint per thread
     * - No need for thread pool sizing
     * - Eliminates thread pool exhaustion issues
     * 
     * Best suited for:
     * - High-concurrency I/O operations
     * - Tasks that spend most time waiting (network, DB)
     * 
     * NOT suitable for:
     * - CPU-intensive tasks (use platform threads)
     * - Tasks holding locks for extended periods
     */
    @Bean(name = "virtualThreadExecutor")
    public Executor virtualThreadExecutor() {
        log.info("Virtual Thread Executor configured (Java 21+)");
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    /**
     * Executor for demonstration of traditional unbounded thread pool.
     * 
     * WARNING: This is generally NOT recommended for production.
     * Included for educational comparison purposes.
     */
    @Bean(name = "cachedExecutor")
    public Executor cachedExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(0);
        executor.setMaxPoolSize(Integer.MAX_VALUE);
        executor.setQueueCapacity(0);
        executor.setThreadNamePrefix("cached-");
        executor.setKeepAliveSeconds(60);
        executor.initialize();
        
        log.info("Cached Executor configured (unbounded - for demo only)");
        
        return executor;
    }
}

