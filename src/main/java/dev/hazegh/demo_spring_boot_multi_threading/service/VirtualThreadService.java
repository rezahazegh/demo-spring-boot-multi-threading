package dev.hazegh.demo_spring_boot_multi_threading.service;

import dev.hazegh.demo_spring_boot_multi_threading.dto.PerformanceResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;

/**
 * Service demonstrating Java 21 Virtual Threads.
 * 
 * Virtual Threads (Project Loom) are lightweight threads managed by the JVM.
 * 
 * Key Concepts:
 * 1. Virtual threads are extremely lightweight (thousands or millions possible)
 * 2. Scheduled on platform threads by the JVM (M:N threading model)
 * 3. Perfect for I/O-bound tasks (network, database, file I/O)
 * 4. Created using Thread.ofVirtual() or Executors.newVirtualThreadPerTaskExecutor()
 * 
 * Platform Threads vs Virtual Threads:
 * 
 * Platform Threads (Traditional):
 * - Heavy weight (~1MB stack per thread)
 * - Limited by OS resources (~thousands)
 * - Mapped 1:1 to OS threads
 * - Good for CPU-bound work
 * 
 * Virtual Threads:
 * - Lightweight (~few KB per thread)
 * - Can create millions
 * - Managed by JVM, scheduled on carrier threads
 * - Excellent for I/O-bound work
 * 
 * When to Use Virtual Threads:
 * ✓ High-concurrency I/O operations
 * ✓ Blocking operations (network calls, database queries)
 * ✓ Request-per-thread model
 * ✓ Simplifying async code
 * 
 * When NOT to Use:
 * ✗ CPU-intensive tasks (use platform threads/ForkJoinPool)
 * ✗ Pinning scenarios (synchronized blocks with long operations)
 * ✗ Thread-local heavy usage (each virtual thread has its own)
 * 
 * Best Practices:
 * - Use for I/O-bound tasks
 * - Avoid long-running synchronized blocks
 * - Don't pool virtual threads (create on-demand)
 * - Use structured concurrency (StructuredTaskScope)
 */
@Slf4j
@Service
public class VirtualThreadService {

    private final Executor virtualThreadExecutor;
    private final Executor platformThreadExecutor;

    public VirtualThreadService(
            @Qualifier("virtualThreadExecutor") Executor virtualThreadExecutor,
            @Qualifier("customExecutor") Executor platformThreadExecutor) {
        this.virtualThreadExecutor = virtualThreadExecutor;
        this.platformThreadExecutor = platformThreadExecutor;
    }

    /**
     * Simple virtual thread execution.
     * 
     * Demonstrates basic virtual thread creation and execution.
     * 
     * @param taskCount Number of tasks to execute
     * @return Execution summary
     */
    public String executeWithVirtualThreads(int taskCount) {
        log.info("Executing {} tasks with virtual threads", taskCount);
        
        LocalDateTime start = LocalDateTime.now();
        CountDownLatch latch = new CountDownLatch(taskCount);
        
        for (int i = 0; i < taskCount; i++) {
            final int taskId = i;
            virtualThreadExecutor.execute(() -> {
                try {
                    log.debug("Virtual thread task {} starting on thread: {}", 
                            taskId, Thread.currentThread());
                    
                    // Simulate I/O operation
                    Thread.sleep(100);
                    
                    log.debug("Virtual thread task {} completed", taskId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }
        
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Execution interrupted", e);
        }
        
        long duration = Duration.between(start, LocalDateTime.now()).toMillis();
        
        String result = String.format("Executed %d virtual thread tasks in %dms", 
                taskCount, duration);
        log.info(result);
        
        return result;
    }

    /**
     * Compare platform threads vs virtual threads.
     * 
     * Shows the performance and scalability difference.
     * 
     * @param taskCount Number of concurrent tasks
     * @return Performance comparison
     */
    public PerformanceResult comparePlatformVsVirtual(int taskCount) {
        log.info("Comparing platform vs virtual threads with {} tasks", taskCount);
        
        // Platform threads
        long platformTime = executeWithExecutor(platformThreadExecutor, taskCount, "Platform");
        
        // Virtual threads
        long virtualTime = executeWithExecutor(virtualThreadExecutor, taskCount, "Virtual");
        
        double speedup = (double) platformTime / virtualTime;
        String winner = virtualTime < platformTime ? "Virtual Threads" : "Platform Threads";
        
        return PerformanceResult.builder()
                .testName("Platform vs Virtual Threads")
                .dataSize(taskCount)
                .sequentialTimeMs(platformTime)  // Using as platform time
                .parallelTimeMs(virtualTime)      // Using as virtual time
                .speedupFactor(speedup)
                .winner(winner)
                .details(String.format(
                        "Executed %d I/O-bound tasks. Platform: %dms, Virtual: %dms. " +
                        "Virtual threads were %.2fx faster.",
                        taskCount, platformTime, virtualTime, speedup))
                .build();
    }

    /**
     * Demonstrates virtual threads with I/O simulation.
     * 
     * Virtual threads excel at I/O-bound operations.
     * 
     * @param concurrentRequests Number of concurrent I/O operations
     * @return Execution result
     */
    public String simulateIOBoundOperations(int concurrentRequests) {
        log.info("Simulating {} concurrent I/O operations with virtual threads", 
                concurrentRequests);
        
        LocalDateTime start = LocalDateTime.now();
        
        List<CompletableFuture<String>> futures = new ArrayList<>();
        
        for (int i = 0; i < concurrentRequests; i++) {
            final int requestId = i;
            CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
                try {
                    // Simulate network I/O (e.g., HTTP call, database query)
                    Thread.sleep(200);
                    
                    return String.format("Request %d completed on %s", 
                            requestId, Thread.currentThread());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return "Request interrupted";
                }
            }, virtualThreadExecutor);
            
            futures.add(future);
        }
        
        // Wait for all to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        
        long duration = Duration.between(start, LocalDateTime.now()).toMillis();
        
        String result = String.format(
                "Completed %d concurrent I/O operations in %dms using virtual threads. " +
                "Average: %.2fms per operation.",
                concurrentRequests, duration, (double) duration / concurrentRequests);
        
        log.info(result);
        return result;
    }

    /**
     * Demonstrates creating virtual threads directly.
     * 
     * Shows low-level virtual thread API usage.
     * 
     * @return Execution result
     */
    public String createVirtualThreadsDirectly() {
        log.info("Creating virtual threads directly using Thread.ofVirtual()");
        
        List<Thread> threads = new ArrayList<>();
        int threadCount = 10000; // Easy to create thousands of virtual threads
        
        LocalDateTime start = LocalDateTime.now();
        
        for (int i = 0; i < threadCount; i++) {
            final int taskId = i;
            
            // Create virtual thread using builder
            Thread vThread = Thread.ofVirtual().start(() -> {
                try {
                    // Simulate work
                    Thread.sleep(10);
                    
                    if (taskId % 1000 == 0) {
                        log.debug("Virtual thread {}: {}", taskId, Thread.currentThread());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            
            threads.add(vThread);
        }
        
        // Wait for all to complete
        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        long duration = Duration.between(start, LocalDateTime.now()).toMillis();
        
        String result = String.format(
                "Created and executed %d virtual threads in %dms. " +
                "This demonstrates the lightweight nature of virtual threads.",
                threadCount, duration);
        
        log.info(result);
        return result;
    }

    /**
     * Demonstrates virtual threads with structured concurrency.
     * 
     * StructuredTaskScope ensures all subtasks complete before returning.
     * 
     * @return Combined results
     */
    public String structuredConcurrency() {
        log.info("Demonstrating structured concurrency with virtual threads");
        
        LocalDateTime start = LocalDateTime.now();
        
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            // Submit multiple tasks
            StructuredTaskScope.Subtask<String> task1 = scope.fork(() -> {
                Thread.sleep(1000);
                return "Task 1 result";
            });
            
            StructuredTaskScope.Subtask<String> task2 = scope.fork(() -> {
                Thread.sleep(1500);
                return "Task 2 result";
            });
            
            StructuredTaskScope.Subtask<String> task3 = scope.fork(() -> {
                Thread.sleep(800);
                return "Task 3 result";
            });
            
            // Wait for all to complete or first failure
            scope.join();
            scope.throwIfFailed();
            
            long duration = Duration.between(start, LocalDateTime.now()).toMillis();
            
            String result = String.format(
                    "Structured concurrency completed in %dms. Results: [%s, %s, %s]",
                    duration, task1.get(), task2.get(), task3.get());
            
            log.info(result);
            return result;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Structured concurrency interrupted", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Task failed in structured concurrency", e);
        }
    }

    /**
     * Stress test showing virtual thread scalability.
     * 
     * Creates a large number of virtual threads to demonstrate scalability.
     * 
     * @param threadCount Number of virtual threads to create
     * @return Execution summary
     */
    public String stressTest(int threadCount) {
        log.info("Starting virtual thread stress test with {} threads", threadCount);
        
        LocalDateTime start = LocalDateTime.now();
        CountDownLatch latch = new CountDownLatch(threadCount);
        
        IntStream.range(0, threadCount).forEach(i -> {
            virtualThreadExecutor.execute(() -> {
                try {
                    // Simulate minimal work
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        });
        
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Stress test interrupted", e);
        }
        
        long duration = Duration.between(start, LocalDateTime.now()).toMillis();
        
        String result = String.format(
                "Stress test completed: %d virtual threads executed in %dms. " +
                "Average: %.2fms per thread.",
                threadCount, duration, (double) duration / threadCount);
        
        log.info(result);
        return result;
    }

    /**
     * Get information about virtual threads.
     * 
     * @return Information string
     */
    public String getVirtualThreadInfo() {
        Thread currentThread = Thread.currentThread();
        boolean isVirtual = currentThread.isVirtual();
        
        String info = String.format(
                "Virtual Thread Information:%n" +
                "  Current thread is virtual: %b%n" +
                "  Current thread: %s%n" +
                "  Available processors: %d%n" +
                "  Note: Virtual threads are scheduled on platform carrier threads",
                isVirtual, currentThread, Runtime.getRuntime().availableProcessors());
        
        log.info(info);
        return info;
    }

    // Helper methods
    
    private long executeWithExecutor(Executor executor, int taskCount, String executorName) {
        LocalDateTime start = LocalDateTime.now();
        CountDownLatch latch = new CountDownLatch(taskCount);
        
        for (int i = 0; i < taskCount; i++) {
            executor.execute(() -> {
                try {
                    // Simulate I/O operation
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }
        
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Execution interrupted", e);
        }
        
        long duration = Duration.between(start, LocalDateTime.now()).toMillis();
        log.info("{} threads: {} tasks completed in {}ms", executorName, taskCount, duration);
        
        return duration;
    }
}

