package dev.hazegh.demo_spring_boot_multi_threading.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Model representing an asynchronous task.
 * Demonstrates proper task tracking for async operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    private String id;
    private String description;
    private TaskStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String result;
    private String errorMessage;
    private String threadName;
    private Integer processingTimeMs;
}

