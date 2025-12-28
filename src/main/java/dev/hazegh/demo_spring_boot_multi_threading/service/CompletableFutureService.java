package dev.hazegh.demo_spring_boot_multi_threading.service;

import dev.hazegh.demo_spring_boot_multi_threading.dto.PerformanceResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * Service demonstrating CompletableFuture best practices.
 * 
 * CompletableFuture is Java's powerful async programming API that allows:
 * 1. Chaining async operations
 * 2. Combining multiple async operations
 * 3. Exception handling in async pipelines
 * 4. Timeout management
 * 5. Custom executor specification
 * 
 * Best Practices:
 * - Use supplyAsync for operations that return a value
 * - Use runAsync for operations with no return value
 * - Always specify an executor (don't use ForkJoinPool.commonPool())
 * - Handle exceptions with exceptionally() or handle()
 * - Use timeouts to prevent hanging operations
 */
@Slf4j
@Service
public class CompletableFutureService {

    private final Executor customExecutor;

    public CompletableFutureService(@Qualifier("customExecutor") Executor customExecutor) {
        this.customExecutor = customExecutor;
    }

    /**
     * Simple async operation using CompletableFuture.
     * 
     * Pattern: supplyAsync with custom executor.
     * 
     * @param input Input value
     * @return CompletableFuture with processed result
     */
    public CompletableFuture<String> simpleAsyncOperation(String input) {
        log.info("Starting simple async operation with input: {}", input);
        
        return CompletableFuture.supplyAsync(() -> {
            String threadName = Thread.currentThread().getName();
            log.info("Processing on thread: {}", threadName);
            
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Task interrupted", e);
            }
            
            return String.format("Processed: %s on thread: %s", input, threadName);
        }, customExecutor);
    }

    /**
     * Chaining async operations using thenApply, thenCompose.
     * 
     * thenApply: Transform the result (sync or async)
     * thenCompose: Chain another async operation (flatMap for futures)
     * 
     * @param value Initial value
     * @return CompletableFuture with final result
     */
    public CompletableFuture<String> chainedOperations(int value) {
        log.info("Starting chained operations with value: {}", value);
        
        return CompletableFuture.supplyAsync(() -> {
            log.info("Step 1: Doubling value on thread: {}", Thread.currentThread().getName());
            sleep(500);
            return value * 2;
        }, customExecutor)
        .thenApply(doubled -> {
            log.info("Step 2: Converting to string on thread: {}", Thread.currentThread().getName());
            sleep(500);
            return "Number: " + doubled;
        })
        .thenCompose(str -> CompletableFuture.supplyAsync(() -> {
            log.info("Step 3: Adding suffix on thread: {}", Thread.currentThread().getName());
            sleep(500);
            return str + " [Processed]";
        }, customExecutor))
        .thenApply(result -> {
            log.info("Final step: Completed chain");
            return result;
        });
    }

    /**
     * Combining multiple independent async operations.
     * 
     * Uses allOf to wait for all futures to complete.
     * Demonstrates parallel execution of independent tasks.
     * 
     * @return CompletableFuture with combined results
     */
    public CompletableFuture<List<String>> combineMultipleOperations() {
        log.info("Starting multiple parallel operations");
        
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
            log.info("Task 1 starting on thread: {}", Thread.currentThread().getName());
            sleep(2000);
            return "Result from Task 1";
        }, customExecutor);
        
        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
            log.info("Task 2 starting on thread: {}", Thread.currentThread().getName());
            sleep(1500);
            return "Result from Task 2";
        }, customExecutor);
        
        CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> {
            log.info("Task 3 starting on thread: {}", Thread.currentThread().getName());
            sleep(1000);
            return "Result from Task 3";
        }, customExecutor);
        
        // Wait for all to complete and collect results
        return CompletableFuture.allOf(future1, future2, future3)
                .thenApply(v -> {
                    log.info("All tasks completed, collecting results");
                    return Arrays.asList(
                            future1.join(),
                            future2.join(),
                            future3.join()
                    );
                });
    }

    /**
     * Using anyOf to get the first completed result.
     * 
     * Useful for scenarios like:
     * - Multiple redundant service calls
     * - Racing different strategies
     * 
     * @return CompletableFuture with first completed result
     */
    public CompletableFuture<String> firstCompletedOperation() {
        log.info("Starting race between multiple operations");
        
        CompletableFuture<String> slow = CompletableFuture.supplyAsync(() -> {
            log.info("Slow task starting");
            sleep(3000);
            return "Slow result";
        }, customExecutor);
        
        CompletableFuture<String> medium = CompletableFuture.supplyAsync(() -> {
            log.info("Medium task starting");
            sleep(2000);
            return "Medium result";
        }, customExecutor);
        
        CompletableFuture<String> fast = CompletableFuture.supplyAsync(() -> {
            log.info("Fast task starting");
            sleep(1000);
            return "Fast result";
        }, customExecutor);
        
        return CompletableFuture.anyOf(slow, medium, fast)
                .thenApply(result -> {
                    log.info("First result received: {}", result);
                    return (String) result;
                });
    }

    /**
     * Exception handling with exceptionally().
     * 
     * exceptionally() provides a fallback value on error.
     * 
     * @param shouldFail Whether to simulate failure
     * @return CompletableFuture with result or fallback
     */
    public CompletableFuture<String> handleException(boolean shouldFail) {
        log.info("Starting operation with error handling (shouldFail: {})", shouldFail);
        
        return CompletableFuture.supplyAsync(() -> {
            sleep(1000);
            
            if (shouldFail) {
                log.error("Simulating failure");
                throw new RuntimeException("Simulated error in async operation");
            }
            
            return "Success result";
        }, customExecutor)
        .exceptionally(ex -> {
            log.error("Exception caught, returning fallback", ex);
            return "Fallback result due to: " + ex.getMessage();
        });
    }

    /**
     * Advanced exception handling with handle().
     * 
     * handle() receives both result and exception, allowing
     * more sophisticated error handling logic.
     * 
     * @param value Input value
     * @return CompletableFuture with handled result
     */
    public CompletableFuture<String> advancedErrorHandling(int value) {
        log.info("Starting operation with advanced error handling");
        
        return CompletableFuture.supplyAsync(() -> {
            sleep(1000);
            
            if (value < 0) {
                throw new IllegalArgumentException("Value must be positive");
            }
            if (value > 100) {
                throw new IllegalArgumentException("Value must be <= 100");
            }
            
            return value * 2;
        }, customExecutor)
        .handle((result, ex) -> {
            if (ex != null) {
                log.error("Error processing value: {}", value, ex);
                return String.format("Error: %s (input was: %d)", ex.getMessage(), value);
            } else {
                log.info("Successfully processed value: {} -> {}", value, result);
                return String.format("Success: %d", result);
            }
        });
    }

    /**
     * Timeout handling using orTimeout() (Java 9+).
     * 
     * Best Practice: Always set timeouts for external operations.
     * 
     * @param durationSeconds How long the task should run
     * @return CompletableFuture that times out if too slow
     */
    public CompletableFuture<String> operationWithTimeout(int durationSeconds) {
        log.info("Starting operation with {}s duration and 3s timeout", durationSeconds);
        
        return CompletableFuture.supplyAsync(() -> {
            log.info("Task starting, will run for {}s", durationSeconds);
            sleep(durationSeconds * 1000);
            return String.format("Completed in %ds", durationSeconds);
        }, customExecutor)
        .orTimeout(3, TimeUnit.SECONDS)
        .exceptionally(ex -> {
            log.error("Operation timed out or failed", ex);
            return "Operation timed out after 3 seconds";
        });
    }

    /**
     * Alternative timeout with fallback using completeOnTimeout().
     * 
     * Provides a default value instead of throwing exception.
     * 
     * @param durationSeconds How long the task should run
     * @return CompletableFuture with result or default
     */
    public CompletableFuture<String> operationWithTimeoutFallback(int durationSeconds) {
        log.info("Starting operation with timeout fallback");
        
        return CompletableFuture.supplyAsync(() -> {
            sleep(durationSeconds * 1000);
            return String.format("Completed in %ds", durationSeconds);
        }, customExecutor)
        .completeOnTimeout("Default value (timed out)", 3, TimeUnit.SECONDS);
    }

    /**
     * Demonstrates performance benefit of parallel async operations.
     * 
     * Compares sequential vs parallel execution time.
     * 
     * @return Performance comparison results
     */
    public CompletableFuture<PerformanceResult> compareSequentialVsParallel() {
        log.info("Starting sequential vs parallel comparison");
        
        return CompletableFuture.supplyAsync(() -> {
            // Sequential execution
            LocalDateTime seqStart = LocalDateTime.now();
            simulateWork(1000);
            simulateWork(1000);
            simulateWork(1000);
            long sequentialTime = Duration.between(seqStart, LocalDateTime.now()).toMillis();
            
            log.info("Sequential execution completed in {}ms", sequentialTime);
            
            // Parallel execution
            LocalDateTime parStart = LocalDateTime.now();
            CompletableFuture<Void> f1 = CompletableFuture.runAsync(() -> simulateWork(1000), customExecutor);
            CompletableFuture<Void> f2 = CompletableFuture.runAsync(() -> simulateWork(1000), customExecutor);
            CompletableFuture<Void> f3 = CompletableFuture.runAsync(() -> simulateWork(1000), customExecutor);
            
            CompletableFuture.allOf(f1, f2, f3).join();
            long parallelTime = Duration.between(parStart, LocalDateTime.now()).toMillis();
            
            log.info("Parallel execution completed in {}ms", parallelTime);
            
            double speedup = (double) sequentialTime / parallelTime;
            
            return PerformanceResult.builder()
                    .testName("CompletableFuture Parallel vs Sequential")
                    .sequentialTimeMs(sequentialTime)
                    .parallelTimeMs(parallelTime)
                    .speedupFactor(speedup)
                    .dataSize(3)
                    .winner(parallelTime < sequentialTime ? "Parallel" : "Sequential")
                    .details(String.format("Parallel execution was %.2fx faster", speedup))
                    .build();
        }, customExecutor);
    }

    // Helper methods
    
    private void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Sleep interrupted", e);
        }
    }
    
    private void simulateWork(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

