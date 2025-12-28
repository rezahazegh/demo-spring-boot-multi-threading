package dev.hazegh.demo_spring_boot_multi_threading.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for task creation requests.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequest {
    private String description;
    private Integer durationSeconds;
    private Boolean shouldFail;
}

