package dev.hazegh.demo_spring_boot_multi_threading.service;

import dev.hazegh.demo_spring_boot_multi_threading.model.Task;
import dev.hazegh.demo_spring_boot_multi_threading.model.TaskStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service demonstrating @Async annotation patterns.
 * 
 * Key Concepts:
 * 1. @Async methods run in a separate thread from the thread pool
 * 2. Methods can return void, Future<T>, or CompletableFuture<T>
 * 3. Must be called from outside the class (proxy-based)
 * 4. Exception handling differs for void vs Future returns
 * 
 * Best Practices Demonstrated:
 * - Proper error handling in async methods
 * - Task tracking and monitoring
 * - Thread naming for debugging
 * - Timeout handling
 */
@Slf4j
@Service
public class AsyncService {

    // In-memory storage for demo purposes (use DB in production)
    private final ConcurrentHashMap<String, Task> taskStore = new ConcurrentHashMap<>();

    /**
     * Simple async method with void return.
     * 
     * Best Practice: Use for fire-and-forget operations.
     * Note: Exceptions are logged but not propagated to caller.
     * 
     * @param taskDescription Description of the task
     */
    @Async("asyncExecutor")
    public void processTaskAsync(String taskDescription) {
        String taskId = UUID.randomUUID().toString();
        log.info("Starting async task: {} on thread: {}", taskId, Thread.currentThread().getName());
        
        Task task = Task.builder()
                .id(taskId)
                .description(taskDescription)
                .status(TaskStatus.RUNNING)
                .startTime(LocalDateTime.now())
                .threadName(Thread.currentThread().getName())
                .build();
        
        taskStore.put(taskId, task);
        
        try {
            // Simulate work
            Thread.sleep(2000);
            
            task.setStatus(TaskStatus.COMPLETED);
            task.setEndTime(LocalDateTime.now());
            task.setResult("Task completed successfully");
            
            log.info("Completed async task: {}", taskId);
            
        } catch (Exception e) {
            log.error("Error in async task: {}", taskId, e);
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            task.setEndTime(LocalDateTime.now());
        }
    }

    /**
     * Async method returning CompletableFuture.
     * 
     * Best Practice: Use when caller needs the result.
     * Allows proper exception handling and composition.
     * 
     * @param taskDescription Description of the task
     * @param durationSeconds How long to simulate work
     * @return CompletableFuture with Task result
     */
    @Async("asyncExecutor")
    public CompletableFuture<Task> processTaskWithResult(String taskDescription, int durationSeconds) {
        String taskId = UUID.randomUUID().toString();
        LocalDateTime startTime = LocalDateTime.now();
        
        log.info("Starting async task with result: {} (duration: {}s) on thread: {}", 
                taskId, durationSeconds, Thread.currentThread().getName());
        
        Task task = Task.builder()
                .id(taskId)
                .description(taskDescription)
                .status(TaskStatus.RUNNING)
                .startTime(startTime)
                .threadName(Thread.currentThread().getName())
                .build();
        
        taskStore.put(taskId, task);
        
        try {
            // Simulate work
            Thread.sleep(durationSeconds * 1000L);
            
            LocalDateTime endTime = LocalDateTime.now();
            int processingTime = (int) java.time.Duration.between(startTime, endTime).toMillis();
            
            task.setStatus(TaskStatus.COMPLETED);
            task.setEndTime(endTime);
            task.setProcessingTimeMs(processingTime);
            task.setResult(String.format("Task completed successfully after %dms", processingTime));
            
            log.info("Completed async task with result: {} in {}ms", taskId, processingTime);
            
            return CompletableFuture.completedFuture(task);
            
        } catch (Exception e) {
            log.error("Error in async task with result: {}", taskId, e);
            
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            task.setEndTime(LocalDateTime.now());
            
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Async method that demonstrates error handling.
     * 
     * This shows how exceptions propagate in CompletableFuture.
     * 
     * @param shouldFail Whether to simulate a failure
     * @return CompletableFuture with result or exception
     */
    @Async("asyncExecutor")
    public CompletableFuture<String> processWithErrorHandling(boolean shouldFail) {
        String threadName = Thread.currentThread().getName();
        log.info("Processing with error handling on thread: {}", threadName);
        
        try {
            Thread.sleep(1000);
            
            if (shouldFail) {
                throw new RuntimeException("Simulated failure in async method");
            }
            
            String result = String.format("Success on thread: %s", threadName);
            log.info("Task succeeded: {}", result);
            return CompletableFuture.completedFuture(result);
            
        } catch (Exception e) {
            log.error("Task failed on thread: {}", threadName, e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Long-running async task with progress logging.
     * 
     * Demonstrates how to handle and monitor long-running operations.
     * 
     * @param taskDescription Description of the task
     * @param steps Number of steps to simulate
     * @return CompletableFuture with final result
     */
    @Async("asyncExecutor")
    public CompletableFuture<Task> processLongRunningTask(String taskDescription, int steps) {
        String taskId = UUID.randomUUID().toString();
        LocalDateTime startTime = LocalDateTime.now();
        String threadName = Thread.currentThread().getName();
        
        log.info("Starting long-running task: {} with {} steps on thread: {}", 
                taskId, steps, threadName);
        
        Task task = Task.builder()
                .id(taskId)
                .description(taskDescription)
                .status(TaskStatus.RUNNING)
                .startTime(startTime)
                .threadName(threadName)
                .build();
        
        taskStore.put(taskId, task);
        
        try {
            for (int i = 1; i <= steps; i++) {
                // Simulate work for each step
                Thread.sleep(1000);
                
                // Update progress
                int progress = (i * 100) / steps;
                log.info("Task {}: {}% complete (step {}/{})", taskId, progress, i, steps);
                
                task.setResult(String.format("Progress: %d%% (%d/%d steps)", progress, i, steps));
            }
            
            LocalDateTime endTime = LocalDateTime.now();
            int processingTime = (int) java.time.Duration.between(startTime, endTime).toMillis();
            
            task.setStatus(TaskStatus.COMPLETED);
            task.setEndTime(endTime);
            task.setProcessingTimeMs(processingTime);
            task.setResult(String.format("All %d steps completed successfully in %dms", steps, processingTime));
            
            log.info("Completed long-running task: {} in {}ms", taskId, processingTime);
            
            return CompletableFuture.completedFuture(task);
            
        } catch (Exception e) {
            log.error("Error in long-running task: {}", taskId, e);
            
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            task.setEndTime(LocalDateTime.now());
            
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Retrieve task status by ID.
     * 
     * @param taskId Task identifier
     * @return Task or null if not found
     */
    public Task getTaskStatus(String taskId) {
        return taskStore.get(taskId);
    }

    /**
     * Get all tasks (for monitoring purposes).
     * 
     * @return All tracked tasks
     */
    public ConcurrentHashMap<String, Task> getAllTasks() {
        return new ConcurrentHashMap<>(taskStore);
    }

    /**
     * Clear all tasks from storage.
     */
    public void clearTasks() {
        int count = taskStore.size();
        taskStore.clear();
        log.info("Cleared {} tasks from storage", count);
    }
}

