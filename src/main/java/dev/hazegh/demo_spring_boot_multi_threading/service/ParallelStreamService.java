package dev.hazegh.demo_spring_boot_multi_threading.service;

import dev.hazegh.demo_spring_boot_multi_threading.dto.PerformanceResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * Service demonstrating Parallel Streams best practices.
 * 
 * Java Parallel Streams use the ForkJoinPool for work-stealing parallelism.
 * 
 * Key Concepts:
 * 1. Parallel streams split data into chunks processed concurrently
 * 2. Uses ForkJoinPool.commonPool() by default (CPU cores - 1 threads)
 * 3. Best for CPU-bound operations on large datasets
 * 4. Has overhead - not always faster than sequential
 * 
 * When to Use Parallel Streams:
 * ✓ Large datasets (>1000 elements typically)
 * ✓ CPU-intensive operations per element
 * ✓ Stateless operations (no shared mutable state)
 * ✓ Order independence
 * 
 * When NOT to Use:
 * ✗ Small datasets (overhead > benefit)
 * ✗ I/O-bound operations (use CompletableFuture instead)
 * ✗ Operations with side effects
 * ✗ Ordered streams where order matters
 * 
 * Best Practices:
 * - Benchmark sequential vs parallel
 * - Avoid boxing/unboxing (use IntStream, LongStream)
 * - Keep operations stateless
 * - Don't use parallel() by default
 */
@Slf4j
@Service
public class ParallelStreamService {

    /**
     * Simple parallel processing example.
     * 
     * Compares sequential vs parallel processing.
     * 
     * @param dataSize Number of elements to process
     * @return Performance comparison result
     */
    public PerformanceResult simpleParallelProcessing(int dataSize) {
        log.info("Starting simple parallel processing with {} elements", dataSize);
        
        // Sequential processing
        LocalDateTime seqStart = LocalDateTime.now();
        long seqSum = LongStream.range(0, dataSize)
                .map(this::expensiveOperation)
                .sum();
        long sequentialTime = Duration.between(seqStart, LocalDateTime.now()).toMillis();
        
        log.info("Sequential processing: sum={}, time={}ms", seqSum, sequentialTime);
        
        // Parallel processing
        LocalDateTime parStart = LocalDateTime.now();
        long parSum = LongStream.range(0, dataSize)
                .parallel()
                .map(this::expensiveOperation)
                .sum();
        long parallelTime = Duration.between(parStart, LocalDateTime.now()).toMillis();
        
        log.info("Parallel processing: sum={}, time={}ms", parSum, parallelTime);
        
        double speedup = (double) sequentialTime / parallelTime;
        
        return PerformanceResult.builder()
                .testName("Simple Parallel Stream")
                .dataSize(dataSize)
                .sequentialTimeMs(sequentialTime)
                .parallelTimeMs(parallelTime)
                .speedupFactor(speedup)
                .winner(parallelTime < sequentialTime ? "Parallel" : "Sequential")
                .details(String.format("Processed %d elements. Parallel was %.2fx faster", 
                        dataSize, speedup))
                .build();
    }

    /**
     * Demonstrates filtering and mapping in parallel.
     * 
     * Shows how parallel streams handle multi-stage operations.
     * 
     * @param dataSize Number of elements
     * @return Performance result
     */
    public PerformanceResult parallelFilterAndMap(int dataSize) {
        log.info("Starting parallel filter and map with {} elements", dataSize);
        
        // Sequential
        LocalDateTime seqStart = LocalDateTime.now();
        long seqResult = IntStream.range(0, dataSize)
                .filter(n -> n % 2 == 0)  // Keep only even numbers
                .map(n -> n * n)           // Square them
                .filter(n -> n % 3 == 0)  // Keep multiples of 3
                .count();
        long sequentialTime = Duration.between(seqStart, LocalDateTime.now()).toMillis();
        
        log.info("Sequential filter/map: result={}, time={}ms", seqResult, sequentialTime);
        
        // Parallel
        LocalDateTime parStart = LocalDateTime.now();
        long parResult = IntStream.range(0, dataSize)
                .parallel()
                .filter(n -> n % 2 == 0)
                .map(n -> n * n)
                .filter(n -> n % 3 == 0)
                .count();
        long parallelTime = Duration.between(parStart, LocalDateTime.now()).toMillis();
        
        log.info("Parallel filter/map: result={}, time={}ms", parResult, parallelTime);
        
        double speedup = (double) sequentialTime / parallelTime;
        
        return PerformanceResult.builder()
                .testName("Parallel Filter and Map")
                .dataSize(dataSize)
                .sequentialTimeMs(sequentialTime)
                .parallelTimeMs(parallelTime)
                .speedupFactor(speedup)
                .winner(parallelTime < sequentialTime ? "Parallel" : "Sequential")
                .details(String.format("Filtered and mapped %d elements, found %d results", 
                        dataSize, parResult))
                .build();
    }

    /**
     * Demonstrates reduction operations in parallel.
     * 
     * Reduction (sum, max, min, etc.) works well with parallel streams.
     * 
     * @param dataSize Number of elements
     * @return Performance result
     */
    public PerformanceResult parallelReduction(int dataSize) {
        log.info("Starting parallel reduction with {} elements", dataSize);
        
        List<Integer> data = generateData(dataSize);
        
        // Sequential reduction
        LocalDateTime seqStart = LocalDateTime.now();
        long seqSum = data.stream()
                .mapToLong(n -> expensiveOperation(n))
                .sum();
        long sequentialTime = Duration.between(seqStart, LocalDateTime.now()).toMillis();
        
        log.info("Sequential reduction: sum={}, time={}ms", seqSum, sequentialTime);
        
        // Parallel reduction
        LocalDateTime parStart = LocalDateTime.now();
        long parSum = data.parallelStream()
                .mapToLong(n -> expensiveOperation(n))
                .sum();
        long parallelTime = Duration.between(parStart, LocalDateTime.now()).toMillis();
        
        log.info("Parallel reduction: sum={}, time={}ms", parSum, parallelTime);
        
        double speedup = (double) sequentialTime / parallelTime;
        
        return PerformanceResult.builder()
                .testName("Parallel Reduction")
                .dataSize(dataSize)
                .sequentialTimeMs(sequentialTime)
                .parallelTimeMs(parallelTime)
                .speedupFactor(speedup)
                .winner(parallelTime < sequentialTime ? "Parallel" : "Sequential")
                .details(String.format("Reduced %d elements to sum=%d", dataSize, parSum))
                .build();
    }

    /**
     * Custom ForkJoinPool for parallel streams.
     * 
     * By default, parallel streams use the common pool.
     * This shows how to use a custom pool with specific parallelism.
     * 
     * @param dataSize Number of elements
     * @param parallelism Desired parallelism level
     * @return Performance result
     */
    public PerformanceResult customForkJoinPool(int dataSize, int parallelism) {
        log.info("Using custom ForkJoinPool with parallelism: {}", parallelism);
        
        try (ForkJoinPool customPool = new ForkJoinPool(parallelism)) {
            LocalDateTime start = LocalDateTime.now();
            
            long result = customPool.submit(() ->
                    LongStream.range(0, dataSize)
                            .parallel()
                            .map(this::expensiveOperation)
                            .sum()
            ).get();
            
            long executionTime = Duration.between(start, LocalDateTime.now()).toMillis();
            
            log.info("Custom pool result: {}, time: {}ms with parallelism: {}", 
                    result, executionTime, parallelism);
            
            return PerformanceResult.builder()
                    .testName("Custom ForkJoinPool")
                    .dataSize(dataSize)
                    .parallelTimeMs(executionTime)
                    .details(String.format("Used custom pool with parallelism=%d, result=%d", 
                            parallelism, result))
                    .build();
                    
        } catch (Exception e) {
            log.error("Error in custom ForkJoinPool execution", e);
            throw new RuntimeException("Custom pool execution failed", e);
        }
    }

    /**
     * Demonstrates when parallel streams are SLOWER.
     * 
     * Small datasets or cheap operations have overhead that makes parallel slower.
     * 
     * @param dataSize Number of elements
     * @return Performance result
     */
    public PerformanceResult whenParallelIsSlower(int dataSize) {
        log.info("Demonstrating when parallel is slower (small dataset or cheap operation)");
        
        // Sequential with cheap operation
        LocalDateTime seqStart = LocalDateTime.now();
        IntStream.range(0, dataSize)
                .mapToLong(n -> n * 2)  // Very cheap operation
                .sum();
        long sequentialTime = Duration.between(seqStart, LocalDateTime.now()).toMillis();
        
        // Parallel with same cheap operation
        LocalDateTime parStart = LocalDateTime.now();
        IntStream.range(0, dataSize)
                .parallel()
                .mapToLong(n -> n * 2)
                .sum();
        long parallelTime = Duration.between(parStart, LocalDateTime.now()).toMillis();
        
        log.info("Sequential: {}ms, Parallel: {}ms", sequentialTime, parallelTime);
        
        String winner = sequentialTime < parallelTime ? "Sequential" : "Parallel";
        double factor = sequentialTime < parallelTime ? 
                (double) parallelTime / sequentialTime : 
                (double) sequentialTime / parallelTime;
        
        return PerformanceResult.builder()
                .testName("When Parallel is Slower")
                .dataSize(dataSize)
                .sequentialTimeMs(sequentialTime)
                .parallelTimeMs(parallelTime)
                .speedupFactor(factor)
                .winner(winner)
                .details(String.format(
                        "%s was %.2fx faster. Parallel streams have overhead that doesn't pay off for cheap operations.",
                        winner, factor))
                .build();
    }

    /**
     * Processes a large dataset to show parallel benefit.
     * 
     * @param numbers List of numbers to process
     * @return Processed results
     */
    public List<Long> processLargeDataset(List<Integer> numbers) {
        log.info("Processing large dataset with {} elements in parallel", numbers.size());
        
        LocalDateTime start = LocalDateTime.now();
        
        List<Long> results = numbers.parallelStream()
                .map(this::expensiveOperation)
                .filter(n -> n % 2 == 0)
                .sorted()
                .toList();
        
        long duration = Duration.between(start, LocalDateTime.now()).toMillis();
        
        log.info("Processed {} elements in {}ms, filtered to {} results", 
                numbers.size(), duration, results.size());
        
        return results;
    }

    /**
     * Get available parallelism level.
     * 
     * @return Number of threads available in common pool
     */
    public int getAvailableParallelism() {
        int parallelism = ForkJoinPool.commonPool().getParallelism();
        log.info("ForkJoinPool.commonPool() parallelism: {}", parallelism);
        return parallelism;
    }

    // Helper methods
    
    /**
     * Simulates an expensive CPU-bound operation.
     * 
     * @param n Input number
     * @return Computed result
     */
    private long expensiveOperation(long n) {
        // Simulate CPU work (e.g., complex calculation)
        long result = n;
        for (int i = 0; i < 100; i++) {
            result = (result * 31 + i) % 1000000007L;
        }
        return result;
    }
    
    /**
     * Generate test data.
     * 
     * @param size Number of elements
     * @return List of integers
     */
    private List<Integer> generateData(int size) {
        List<Integer> data = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            data.add(i);
        }
        return data;
    }
}

