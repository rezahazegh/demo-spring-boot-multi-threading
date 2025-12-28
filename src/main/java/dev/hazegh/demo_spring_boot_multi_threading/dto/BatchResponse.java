package dev.hazegh.demo_spring_boot_multi_threading.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for batch operation responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchResponse {
    private Integer totalTasks;
    private Integer completedTasks;
    private Integer failedTasks;
    private Long totalProcessingTimeMs;
    private List<TaskResponse> tasks;
    private String summary;
}

