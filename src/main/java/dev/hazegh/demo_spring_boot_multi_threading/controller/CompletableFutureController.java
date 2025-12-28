package dev.hazegh.demo_spring_boot_multi_threading.controller;

import dev.hazegh.demo_spring_boot_multi_threading.dto.PerformanceResult;
import dev.hazegh.demo_spring_boot_multi_threading.service.CompletableFutureService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Controller demonstrating CompletableFuture patterns.
 * 
 * Shows advanced async composition, error handling, and timeout patterns.
 */
@Slf4j
@RestController
@RequestMapping("/api/cf")
public class CompletableFutureController {

    private final CompletableFutureService cfService;

    public CompletableFutureController(CompletableFutureService cfService) {
        this.cfService = cfService;
    }

    /**
     * Simple async operation.
     * 
     * GET /api/cf/simple?input=test
     * 
     * @param input Input value
     * @return Async result
     */
    @GetMapping("/simple")
    public CompletableFuture<ResponseEntity<String>> simpleOperation(
            @RequestParam String input) {
        
        log.info("Simple CF operation with input: {}", input);
        
        return cfService.simpleAsyncOperation(input)
                .thenApply(ResponseEntity::ok);
    }

    /**
     * Chained async operations.
     * 
     * GET /api/cf/chain?value=10
     * 
     * Demonstrates thenApply and thenCompose.
     * 
     * @param value Initial value
     * @return Chained result
     */
    @GetMapping("/chain")
    public CompletableFuture<ResponseEntity<String>> chainOperations(
            @RequestParam(defaultValue = "10") int value) {
        
        log.info("Starting chained operations with value: {}", value);
        
        return cfService.chainedOperations(value)
                .thenApply(ResponseEntity::ok)
                .exceptionally(ex -> {
                    log.error("Chain operation failed", ex);
                    return ResponseEntity.internalServerError()
                            .body("Chain failed: " + ex.getMessage());
                });
    }

    /**
     * Combine multiple async operations.
     * 
     * GET /api/cf/combine
     * 
     * Uses allOf to wait for multiple operations.
     * 
     * @return Combined results
     */
    @GetMapping("/combine")
    public CompletableFuture<ResponseEntity<List<String>>> combineOperations() {
        log.info("Combining multiple async operations");
        
        return cfService.combineMultipleOperations()
                .thenApply(ResponseEntity::ok)
                .exceptionally(ex -> {
                    log.error("Combine operation failed", ex);
                    return ResponseEntity.internalServerError().body(List.of());
                });
    }

    /**
     * First completed operation (race).
     * 
     * GET /api/cf/race
     * 
     * Uses anyOf to get the fastest result.
     * 
     * @return First completed result
     */
    @GetMapping("/race")
    public CompletableFuture<ResponseEntity<String>> raceOperations() {
        log.info("Racing multiple operations");
        
        return cfService.firstCompletedOperation()
                .thenApply(ResponseEntity::ok);
    }

    /**
     * Exception handling with fallback.
     * 
     * GET /api/cf/error-handling?shouldFail=true
     * 
     * @param shouldFail Whether to simulate failure
     * @return Result or fallback
     */
    @GetMapping("/error-handling")
    public CompletableFuture<ResponseEntity<String>> errorHandling(
            @RequestParam(defaultValue = "false") boolean shouldFail) {
        
        log.info("Testing error handling (shouldFail: {})", shouldFail);
        
        return cfService.handleException(shouldFail)
                .thenApply(ResponseEntity::ok);
    }

    /**
     * Advanced error handling.
     * 
     * GET /api/cf/advanced-error?value=50
     * 
     * @param value Input value
     * @return Handled result
     */
    @GetMapping("/advanced-error")
    public CompletableFuture<ResponseEntity<String>> advancedErrorHandling(
            @RequestParam int value) {
        
        log.info("Advanced error handling with value: {}", value);
        
        return cfService.advancedErrorHandling(value)
                .thenApply(ResponseEntity::ok);
    }

    /**
     * Operation with timeout.
     * 
     * GET /api/cf/timeout?durationSeconds=2
     * 
     * Demonstrates timeout handling (3 second timeout).
     * 
     * @param durationSeconds How long the operation should run
     * @return Result or timeout message
     */
    @GetMapping("/timeout")
    public CompletableFuture<ResponseEntity<String>> operationWithTimeout(
            @RequestParam(defaultValue = "2") int durationSeconds) {
        
        log.info("Testing timeout with {}s duration (3s timeout)", durationSeconds);
        
        return cfService.operationWithTimeout(durationSeconds)
                .thenApply(ResponseEntity::ok);
    }

    /**
     * Operation with timeout fallback.
     * 
     * GET /api/cf/timeout-fallback?durationSeconds=4
     * 
     * Uses completeOnTimeout for default value.
     * 
     * @param durationSeconds How long the operation should run
     * @return Result or default value
     */
    @GetMapping("/timeout-fallback")
    public CompletableFuture<ResponseEntity<String>> operationWithTimeoutFallback(
            @RequestParam(defaultValue = "4") int durationSeconds) {
        
        log.info("Testing timeout with fallback: {}s duration", durationSeconds);
        
        return cfService.operationWithTimeoutFallback(durationSeconds)
                .thenApply(ResponseEntity::ok);
    }

    /**
     * Performance comparison: sequential vs parallel.
     * 
     * GET /api/cf/performance
     * 
     * @return Performance metrics
     */
    @GetMapping("/performance")
    public CompletableFuture<ResponseEntity<PerformanceResult>> performanceComparison() {
        log.info("Running performance comparison");
        
        return cfService.compareSequentialVsParallel()
                .thenApply(ResponseEntity::ok)
                .exceptionally(ex -> {
                    log.error("Performance comparison failed", ex);
                    return ResponseEntity.internalServerError().build();
                });
    }
}

