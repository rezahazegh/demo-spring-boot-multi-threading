package dev.hazegh.demo_spring_boot_multi_threading.controller;

import dev.hazegh.demo_spring_boot_multi_threading.dto.PerformanceResult;
import dev.hazegh.demo_spring_boot_multi_threading.service.VirtualThreadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller demonstrating Java 21 Virtual Threads.
 * 
 * Shows virtual thread benefits and comparisons with platform threads.
 */
@Slf4j
@RestController
@RequestMapping("/api/virtual")
public class VirtualThreadController {

    private final VirtualThreadService virtualThreadService;

    public VirtualThreadController(VirtualThreadService virtualThreadService) {
        this.virtualThreadService = virtualThreadService;
    }

    /**
     * Execute tasks with virtual threads.
     * 
     * GET /api/virtual/execute?taskCount=100
     * 
     * @param taskCount Number of tasks to execute
     * @return Execution summary
     */
    @GetMapping("/execute")
    public ResponseEntity<String> executeWithVirtualThreads(
            @RequestParam(defaultValue = "100") int taskCount) {
        
        log.info("Executing {} tasks with virtual threads", taskCount);
        
        String result = virtualThreadService.executeWithVirtualThreads(taskCount);
        return ResponseEntity.ok(result);
    }

    /**
     * Compare platform threads vs virtual threads.
     * 
     * GET /api/virtual/compare?taskCount=100
     * 
     * Shows performance difference for I/O-bound tasks.
     * 
     * @param taskCount Number of concurrent tasks
     * @return Performance comparison
     */
    @GetMapping("/compare")
    public ResponseEntity<PerformanceResult> comparePlatformVsVirtual(
            @RequestParam(defaultValue = "100") int taskCount) {
        
        log.info("Comparing platform vs virtual threads with {} tasks", taskCount);
        
        PerformanceResult result = virtualThreadService.comparePlatformVsVirtual(taskCount);
        return ResponseEntity.ok(result);
    }

    /**
     * Simulate I/O-bound operations.
     * 
     * GET /api/virtual/io-simulation?concurrentRequests=1000
     * 
     * Virtual threads excel at I/O-bound operations.
     * 
     * @param concurrentRequests Number of concurrent I/O operations
     * @return Execution result
     */
    @GetMapping("/io-simulation")
    public ResponseEntity<String> simulateIOBoundOperations(
            @RequestParam(defaultValue = "1000") int concurrentRequests) {
        
        log.info("Simulating {} concurrent I/O operations", concurrentRequests);
        
        String result = virtualThreadService.simulateIOBoundOperations(concurrentRequests);
        return ResponseEntity.ok(result);
    }

    /**
     * Create virtual threads directly.
     * 
     * GET /api/virtual/create-directly
     * 
     * Demonstrates low-level virtual thread API.
     * Creates 10,000 virtual threads to show scalability.
     * 
     * @return Execution result
     */
    @GetMapping("/create-directly")
    public ResponseEntity<String> createVirtualThreadsDirectly() {
        log.info("Creating virtual threads directly");
        
        String result = virtualThreadService.createVirtualThreadsDirectly();
        return ResponseEntity.ok(result);
    }

    /**
     * Structured concurrency demo.
     * 
     * GET /api/virtual/structured-concurrency
     * 
     * Shows Java 21 StructuredTaskScope.
     * 
     * @return Combined results
     */
    @GetMapping("/structured-concurrency")
    public ResponseEntity<String> structuredConcurrency() {
        log.info("Demonstrating structured concurrency");
        
        try {
            String result = virtualThreadService.structuredConcurrency();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Structured concurrency failed", e);
            return ResponseEntity.internalServerError()
                    .body("Structured concurrency failed: " + e.getMessage());
        }
    }

    /**
     * Stress test with virtual threads.
     * 
     * GET /api/virtual/stress-test?threadCount=10000
     * 
     * Shows virtual thread scalability.
     * 
     * @param threadCount Number of virtual threads
     * @return Execution summary
     */
    @GetMapping("/stress-test")
    public ResponseEntity<String> stressTest(
            @RequestParam(defaultValue = "10000") int threadCount) {
        
        log.info("Running stress test with {} virtual threads", threadCount);
        
        String result = virtualThreadService.stressTest(threadCount);
        return ResponseEntity.ok(result);
    }

    /**
     * Get virtual thread information.
     * 
     * GET /api/virtual/info
     * 
     * @return Virtual thread information
     */
    @GetMapping("/info")
    public ResponseEntity<String> getVirtualThreadInfo() {
        String info = virtualThreadService.getVirtualThreadInfo();
        return ResponseEntity.ok(info);
    }
}

