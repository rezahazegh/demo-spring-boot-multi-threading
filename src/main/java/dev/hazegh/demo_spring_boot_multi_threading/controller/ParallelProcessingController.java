package dev.hazegh.demo_spring_boot_multi_threading.controller;

import dev.hazegh.demo_spring_boot_multi_threading.dto.PerformanceResult;
import dev.hazegh.demo_spring_boot_multi_threading.service.ParallelStreamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller demonstrating Parallel Streams.
 * 
 * Shows when to use parallel streams and performance comparisons.
 */
@Slf4j
@RestController
@RequestMapping("/api/parallel")
public class ParallelProcessingController {

    private final ParallelStreamService parallelStreamService;

    public ParallelProcessingController(ParallelStreamService parallelStreamService) {
        this.parallelStreamService = parallelStreamService;
    }

    /**
     * Simple parallel processing demo.
     * 
     * GET /api/parallel/simple?dataSize=1000
     * 
     * @param dataSize Number of elements to process
     * @return Performance comparison
     */
    @GetMapping("/simple")
    public ResponseEntity<PerformanceResult> simpleParallelProcessing(
            @RequestParam(defaultValue = "1000") int dataSize) {
        
        log.info("Simple parallel processing with dataSize: {}", dataSize);
        
        PerformanceResult result = parallelStreamService.simpleParallelProcessing(dataSize);
        return ResponseEntity.ok(result);
    }

    /**
     * Parallel filter and map operations.
     * 
     * GET /api/parallel/filter-map?dataSize=10000
     * 
     * @param dataSize Number of elements
     * @return Performance result
     */
    @GetMapping("/filter-map")
    public ResponseEntity<PerformanceResult> parallelFilterAndMap(
            @RequestParam(defaultValue = "10000") int dataSize) {
        
        log.info("Parallel filter and map with dataSize: {}", dataSize);
        
        PerformanceResult result = parallelStreamService.parallelFilterAndMap(dataSize);
        return ResponseEntity.ok(result);
    }

    /**
     * Parallel reduction operations.
     * 
     * GET /api/parallel/reduction?dataSize=5000
     * 
     * @param dataSize Number of elements
     * @return Performance result
     */
    @GetMapping("/reduction")
    public ResponseEntity<PerformanceResult> parallelReduction(
            @RequestParam(defaultValue = "5000") int dataSize) {
        
        log.info("Parallel reduction with dataSize: {}", dataSize);
        
        PerformanceResult result = parallelStreamService.parallelReduction(dataSize);
        return ResponseEntity.ok(result);
    }

    /**
     * Custom ForkJoinPool demo.
     * 
     * GET /api/parallel/custom-pool?dataSize=1000&parallelism=4
     * 
     * @param dataSize Number of elements
     * @param parallelism Desired parallelism level
     * @return Performance result
     */
    @GetMapping("/custom-pool")
    public ResponseEntity<PerformanceResult> customForkJoinPool(
            @RequestParam(defaultValue = "1000") int dataSize,
            @RequestParam(defaultValue = "4") int parallelism) {
        
        log.info("Custom ForkJoinPool: dataSize={}, parallelism={}", dataSize, parallelism);
        
        PerformanceResult result = parallelStreamService.customForkJoinPool(dataSize, parallelism);
        return ResponseEntity.ok(result);
    }

    /**
     * Demonstrate when parallel is SLOWER.
     * 
     * GET /api/parallel/when-slower?dataSize=100
     * 
     * Shows parallel overhead with small datasets.
     * 
     * @param dataSize Number of elements (use small number)
     * @return Performance result
     */
    @GetMapping("/when-slower")
    public ResponseEntity<PerformanceResult> whenParallelIsSlower(
            @RequestParam(defaultValue = "100") int dataSize) {
        
        log.info("Demonstrating when parallel is slower with dataSize: {}", dataSize);
        
        PerformanceResult result = parallelStreamService.whenParallelIsSlower(dataSize);
        return ResponseEntity.ok(result);
    }

    /**
     * Process large dataset.
     * 
     * POST /api/parallel/process
     * 
     * @param numbers List of numbers to process
     * @return Processed results
     */
    @PostMapping("/process")
    public ResponseEntity<List<Long>> processLargeDataset(
            @RequestBody(required = false) List<Integer> numbers) {
        
        // Generate data if not provided
        if (numbers == null || numbers.isEmpty()) {
            numbers = new ArrayList<>();
            for (int i = 0; i < 10000; i++) {
                numbers.add(i);
            }
            log.info("Generated default dataset with 10000 elements");
        } else {
            log.info("Processing dataset with {} elements", numbers.size());
        }
        
        List<Long> results = parallelStreamService.processLargeDataset(numbers);
        return ResponseEntity.ok(results);
    }

    /**
     * Get available parallelism.
     * 
     * GET /api/parallel/parallelism
     * 
     * @return Available parallelism level
     */
    @GetMapping("/parallelism")
    public ResponseEntity<String> getAvailableParallelism() {
        int parallelism = parallelStreamService.getAvailableParallelism();
        
        String message = String.format(
                "ForkJoinPool.commonPool() parallelism: %d%n" +
                "Available processors: %d%n" +
                "Note: Parallelism is typically (processors - 1)",
                parallelism, Runtime.getRuntime().availableProcessors());
        
        return ResponseEntity.ok(message);
    }

    /**
     * Comprehensive comparison.
     * 
     * GET /api/parallel/compare
     * 
     * Runs multiple tests to compare performance.
     * 
     * @return List of performance results
     */
    @GetMapping("/compare")
    public ResponseEntity<List<PerformanceResult>> comprehensiveComparison() {
        log.info("Running comprehensive parallel vs sequential comparison");
        
        List<PerformanceResult> results = new ArrayList<>();
        
        // Test 1: Small dataset (parallel should be slower)
        results.add(parallelStreamService.whenParallelIsSlower(100));
        
        // Test 2: Medium dataset
        results.add(parallelStreamService.simpleParallelProcessing(1000));
        
        // Test 3: Large dataset (parallel should win)
        results.add(parallelStreamService.simpleParallelProcessing(5000));
        
        // Test 4: Filter and map
        results.add(parallelStreamService.parallelFilterAndMap(10000));
        
        return ResponseEntity.ok(results);
    }
}

