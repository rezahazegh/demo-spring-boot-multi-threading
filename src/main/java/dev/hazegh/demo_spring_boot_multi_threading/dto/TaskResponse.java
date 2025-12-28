package dev.hazegh.demo_spring_boot_multi_threading.dto;

import dev.hazegh.demo_spring_boot_multi_threading.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for task responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    private String taskId;
    private String description;
    private TaskStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String result;
    private String errorMessage;
    private String threadName;
    private Integer processingTimeMs;
    private String message;
}

