package dev.hazegh.demo_spring_boot_multi_threading.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for performance comparison results.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceResult {
    private String testName;
    private Long sequentialTimeMs;
    private Long parallelTimeMs;
    private Double speedupFactor;
    private Integer dataSize;
    private String winner;
    private String details;
}

