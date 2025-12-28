package dev.hazegh.demo_spring_boot_multi_threading.controller;

import dev.hazegh.demo_spring_boot_multi_threading.service.ScheduledTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for monitoring scheduled tasks.
 * 
 * Note: Scheduled tasks run automatically in the background.
 * This controller provides endpoints to monitor their execution.
 */
@Slf4j
@RestController
@RequestMapping("/api/scheduled")
public class ScheduledTaskController {

    private final ScheduledTaskService scheduledTaskService;

    public ScheduledTaskController(ScheduledTaskService scheduledTaskService) {
        this.scheduledTaskService = scheduledTaskService;
    }

    /**
     * Get scheduled task execution statistics.
     * 
     * GET /api/scheduled/stats
     * 
     * @return Execution statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<String> getExecutionStats() {
        log.info("Retrieving scheduled task stats");
        
        String stats = scheduledTaskService.getExecutionStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Reset scheduled task counters.
     * 
     * POST /api/scheduled/reset
     * 
     * @return Success message
     */
    @PostMapping("/reset")
    public ResponseEntity<String> resetCounters() {
        log.info("Resetting scheduled task counters");
        
        scheduledTaskService.resetCounters();
        return ResponseEntity.ok("Scheduled task counters reset successfully");
    }

    /**
     * Information about scheduled tasks.
     * 
     * GET /api/scheduled/info
     * 
     * @return Information message
     */
    @GetMapping("/info")
    public ResponseEntity<String> getInfo() {
        String info = """
                Scheduled Tasks Information:
                
                This application runs several scheduled tasks in the background:
                
                1. Fixed Rate Task (every 5 seconds)
                   - Executes at fixed intervals regardless of completion time
                   - Pattern: Start-to-start timing
                   
                2. Fixed Delay Task (3 seconds after completion)
                   - Waits for completion before scheduling next execution
                   - Pattern: End-to-start timing
                   
                3. Cron Task (every 10 seconds)
                   - Uses cron expression: "0/10 * * * * ?"
                   - Pattern: Time-based scheduling
                   
                4. Configurable Task (configurable interval)
                   - Rate set via application.properties
                   - Default: 60 seconds
                   
                5. Long Running Task (every 8 seconds)
                   - Demonstrates handling of tasks longer than interval
                
                Check logs to see task executions in real-time.
                Use /api/scheduled/stats to see execution counts.
                Use Spring Boot Actuator /actuator/scheduledtasks for more details.
                """;
        
        return ResponseEntity.ok(info);
    }
}

