package dev.hazegh.demo_spring_boot_multi_threading.controller;

import dev.hazegh.demo_spring_boot_multi_threading.dto.BatchResponse;
import dev.hazegh.demo_spring_boot_multi_threading.dto.TaskRequest;
import dev.hazegh.demo_spring_boot_multi_threading.dto.TaskResponse;
import dev.hazegh.demo_spring_boot_multi_threading.model.Task;
import dev.hazegh.demo_spring_boot_multi_threading.service.AsyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Controller demonstrating @Async patterns via REST API.
 * 
 * Endpoints showcase different async patterns:
 * - Fire-and-forget async operations
 * - Async operations with result tracking
 * - Batch async processing
 * - Error handling in async context
 */
@Slf4j
@RestController
@RequestMapping("/api/async")
public class AsyncController {

    private final AsyncService asyncService;

    public AsyncController(AsyncService asyncService) {
        this.asyncService = asyncService;
    }

    /**
     * Simple async operation (fire-and-forget).
     * 
     * POST /api/async/process
     * 
     * Request body: {"description": "Task description", "durationSeconds": 2}
     * 
     * @param request Task request
     * @return Immediate response
     */
    @PostMapping("/process")
    public ResponseEntity<TaskResponse> processAsync(@RequestBody TaskRequest request) {
        log.info("Received async process request: {}", request.getDescription());
        
        asyncService.processTaskAsync(request.getDescription());
        
        TaskResponse response = TaskResponse.builder()
                .message("Task submitted successfully and is processing asynchronously")
                .build();
        
        return ResponseEntity.accepted().body(response);
    }

    /**
     * Async operation with result.
     * 
     * POST /api/async/process-with-result
     * 
     * Returns a Future that can be polled or awaited.
     * 
     * @param request Task request
     * @return CompletableFuture with task result
     */
    @PostMapping("/process-with-result")
    public CompletableFuture<ResponseEntity<TaskResponse>> processAsyncWithResult(
            @RequestBody TaskRequest request) {
        
        log.info("Received async process request with result: {}", request.getDescription());
        
        int duration = request.getDurationSeconds() != null ? request.getDurationSeconds() : 2;
        
        return asyncService.processTaskWithResult(request.getDescription(), duration)
                .thenApply(task -> {
                    TaskResponse response = mapTaskToResponse(task);
                    return ResponseEntity.ok(response);
                })
                .exceptionally(ex -> {
                    log.error("Error processing async task", ex);
                    TaskResponse errorResponse = TaskResponse.builder()
                            .message("Task processing failed")
                            .errorMessage(ex.getMessage())
                            .build();
                    return ResponseEntity.internalServerError().body(errorResponse);
                });
    }

    /**
     * Batch async processing.
     * 
     * POST /api/async/batch
     * 
     * Request body: {"tasks": [{"description": "Task 1", "durationSeconds": 2}, ...]}
     * 
     * Processes multiple tasks concurrently.
     * 
     * @param tasks List of task requests
     * @return CompletableFuture with batch results
     */
    @PostMapping("/batch")
    public CompletableFuture<ResponseEntity<BatchResponse>> processBatch(
            @RequestBody List<TaskRequest> tasks) {
        
        log.info("Received batch request with {} tasks", tasks.size());
        
        long startTime = System.currentTimeMillis();
        
        // Submit all tasks asynchronously
        List<CompletableFuture<Task>> futures = new ArrayList<>();
        
        for (TaskRequest task : tasks) {
            int duration = task.getDurationSeconds() != null ? task.getDurationSeconds() : 1;
            CompletableFuture<Task> future = asyncService.processTaskWithResult(
                    task.getDescription(), duration);
            futures.add(future);
        }
        
        // Wait for all tasks to complete
        CompletableFuture<Void> allTasks = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0]));
        
        return allTasks.thenApply(v -> {
            List<TaskResponse> taskResponses = new ArrayList<>();
            int completedCount = 0;
            int failedCount = 0;
            
            for (CompletableFuture<Task> future : futures) {
                try {
                    Task task = future.join();
                    taskResponses.add(mapTaskToResponse(task));
                    
                    switch (task.getStatus()) {
                        case COMPLETED -> completedCount++;
                        case FAILED -> failedCount++;
                        case RUNNING, PENDING, CANCELLED -> {
                            // Count as neither completed nor failed
                        }
                    }
                } catch (Exception e) {
                    failedCount++;
                    log.error("Error retrieving task result", e);
                }
            }
            
            long totalTime = System.currentTimeMillis() - startTime;
            
            BatchResponse response = BatchResponse.builder()
                    .totalTasks(tasks.size())
                    .completedTasks(completedCount)
                    .failedTasks(failedCount)
                    .totalProcessingTimeMs(totalTime)
                    .tasks(taskResponses)
                    .summary(String.format("Processed %d tasks in %dms (%d succeeded, %d failed)",
                            tasks.size(), totalTime, completedCount, failedCount))
                    .build();
            
            return ResponseEntity.ok(response);
        });
    }

    /**
     * Get task status by ID.
     * 
     * GET /api/async/status/{taskId}
     * 
     * @param taskId Task identifier
     * @return Task status
     */
    @GetMapping("/status/{taskId}")
    public ResponseEntity<TaskResponse> getTaskStatus(@PathVariable String taskId) {
        log.info("Retrieving status for task: {}", taskId);
        
        Task task = asyncService.getTaskStatus(taskId);
        
        if (task == null) {
            return ResponseEntity.notFound().build();
        }
        
        TaskResponse response = mapTaskToResponse(task);
        return ResponseEntity.ok(response);
    }

    /**
     * Long-running async task with progress.
     * 
     * POST /api/async/long-running
     * 
     * @param steps Number of steps to simulate
     * @return CompletableFuture with result
     */
    @PostMapping("/long-running")
    public CompletableFuture<ResponseEntity<TaskResponse>> longRunningTask(
            @RequestParam(defaultValue = "5") int steps) {
        
        log.info("Starting long-running task with {} steps", steps);
        
        return asyncService.processLongRunningTask("Long-running task", steps)
                .thenApply(task -> ResponseEntity.ok(mapTaskToResponse(task)))
                .exceptionally(ex -> {
                    log.error("Long-running task failed", ex);
                    TaskResponse errorResponse = TaskResponse.builder()
                            .message("Long-running task failed")
                            .errorMessage(ex.getMessage())
                            .build();
                    return ResponseEntity.internalServerError().body(errorResponse);
                });
    }

    /**
     * Test error handling in async operations.
     * 
     * GET /api/async/test-error
     * 
     * @param shouldFail Whether to simulate failure
     * @return Result or error
     */
    @GetMapping("/test-error")
    public CompletableFuture<ResponseEntity<String>> testErrorHandling(
            @RequestParam(defaultValue = "false") boolean shouldFail) {
        
        log.info("Testing error handling (shouldFail: {})", shouldFail);
        
        return asyncService.processWithErrorHandling(shouldFail)
                .thenApply(result -> ResponseEntity.ok(result))
                .exceptionally(ex -> {
                    log.error("Expected error occurred", ex);
                    return ResponseEntity.internalServerError()
                            .body("Error: " + ex.getMessage());
                });
    }

    /**
     * Get all tasks (for monitoring).
     * 
     * GET /api/async/all
     * 
     * @return All tracked tasks
     */
    @GetMapping("/all")
    public ResponseEntity<List<TaskResponse>> getAllTasks() {
        log.info("Retrieving all tasks");
        
        Map<String, Task> allTasks = asyncService.getAllTasks();
        
        List<TaskResponse> responses = allTasks.values().stream()
                .map(this::mapTaskToResponse)
                .toList();
        
        return ResponseEntity.ok(responses);
    }

    /**
     * Clear all tasks.
     * 
     * DELETE /api/async/clear
     * 
     * @return Success message
     */
    @DeleteMapping("/clear")
    public ResponseEntity<String> clearTasks() {
        log.info("Clearing all tasks");
        asyncService.clearTasks();
        return ResponseEntity.ok("All tasks cleared successfully");
    }

    // Helper methods
    
    private TaskResponse mapTaskToResponse(Task task) {
        return TaskResponse.builder()
                .taskId(task.getId())
                .description(task.getDescription())
                .status(task.getStatus())
                .startTime(task.getStartTime())
                .endTime(task.getEndTime())
                .result(task.getResult())
                .errorMessage(task.getErrorMessage())
                .threadName(task.getThreadName())
                .processingTimeMs(task.getProcessingTimeMs())
                .build();
    }
}

