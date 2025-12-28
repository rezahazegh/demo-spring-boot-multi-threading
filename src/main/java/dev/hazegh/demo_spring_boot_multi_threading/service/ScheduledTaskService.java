package dev.hazegh.demo_spring_boot_multi_threading.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service demonstrating @Scheduled annotation patterns.
 * 
 * Spring's @Scheduled annotation provides declarative scheduling:
 * 1. fixedRate: Execute at fixed intervals (start-to-start)
 * 2. fixedDelay: Execute with fixed delay between executions (end-to-start)
 * 3. cron: Execute based on cron expression
 * 4. initialDelay: Delay first execution
 * 
 * Key Concepts:
 * - By default, scheduled tasks run in a single thread sequentially
 * - Long-running tasks block subsequent executions
 * - Use separate thread pool for scheduled tasks (configured in ThreadPoolConfig)
 * 
 * Best Practices:
 * - Keep scheduled tasks short or use @Async for long operations
 * - Use fixedDelay for tasks that should not overlap
 * - Use fixedRate for time-sensitive periodic tasks
 * - Use cron for specific timing requirements
 * - Add proper error handling (exceptions kill the schedule)
 */
@Slf4j
@Service
public class ScheduledTaskService {

    private final AtomicInteger fixedRateCounter = new AtomicInteger(0);
    private final AtomicInteger fixedDelayCounter = new AtomicInteger(0);
    private final AtomicInteger cronCounter = new AtomicInteger(0);
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /**
     * Fixed Rate Scheduling.
     * 
     * Executes every 5 seconds, starting 5 seconds after initialization.
     * 
     * Pattern: Start-to-start interval
     * If task takes longer than interval, next execution starts immediately when done.
     * 
     * Use Case: Regular heartbeat, periodic health checks
     */
    @Scheduled(fixedRate = 5000, initialDelay = 5000)
    public void fixedRateTask() {
        int count = fixedRateCounter.incrementAndGet();
        String time = LocalDateTime.now().format(formatter);
        String threadName = Thread.currentThread().getName();
        
        log.info("[FIXED-RATE] Execution #{} at {} on thread: {}", count, time, threadName);
        
        try {
            // Simulate work that varies in duration
            int workTime = 1000 + (count % 3) * 500; // 1.0s, 1.5s, or 2.0s
            Thread.sleep(workTime);
            log.info("[FIXED-RATE] Execution #{} completed after {}ms", count, workTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[FIXED-RATE] Task interrupted", e);
        } catch (Exception e) {
            // Important: Catch all exceptions or the schedule stops
            log.error("[FIXED-RATE] Error in scheduled task", e);
        }
    }

    /**
     * Fixed Delay Scheduling.
     * 
     * Executes 3 seconds after the previous execution completes.
     * 
     * Pattern: End-to-start delay
     * Guarantees no overlap between executions.
     * 
     * Use Case: Tasks that should not run concurrently (e.g., batch processing)
     */
    @Scheduled(fixedDelay = 3000, initialDelay = 10000)
    public void fixedDelayTask() {
        int count = fixedDelayCounter.incrementAndGet();
        String time = LocalDateTime.now().format(formatter);
        String threadName = Thread.currentThread().getName();
        
        log.info("[FIXED-DELAY] Execution #{} at {} on thread: {}", count, time, threadName);
        
        try {
            // Simulate variable work duration
            int workTime = 2000 + (count % 2) * 1000; // 2s or 3s
            Thread.sleep(workTime);
            log.info("[FIXED-DELAY] Execution #{} completed after {}ms. Next run in 3s", count, workTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[FIXED-DELAY] Task interrupted", e);
        } catch (Exception e) {
            log.error("[FIXED-DELAY] Error in scheduled task", e);
        }
    }

    /**
     * Cron Expression Scheduling.
     * 
     * Executes every 10 seconds: "0/10 * * * * ?"
     * 
     * Cron format: second minute hour day month weekday
     * 
     * Examples:
     * - "0 0 * * * *"       - Every hour at minute 0
     * - "0 0 8 * * *"       - Every day at 8:00 AM
     * - "0 0 0 * * MON"     - Every Monday at midnight
     * - "0 0/30 * * * *"    - Every 30 minutes
     * - "0 0 9-17 * * MON-FRI" - Business hours (9 AM - 5 PM, Mon-Fri)
     * 
     * Use Case: Business-aligned schedules (daily reports, nightly batches)
     */
    @Scheduled(cron = "0/10 * * * * ?")
    public void cronTask() {
        int count = cronCounter.incrementAndGet();
        String time = LocalDateTime.now().format(formatter);
        String threadName = Thread.currentThread().getName();
        
        log.info("[CRON] Execution #{} at {} on thread: {}", count, time, threadName);
        
        try {
            Thread.sleep(1000);
            log.info("[CRON] Execution #{} completed", count);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[CRON] Task interrupted", e);
        } catch (Exception e) {
            log.error("[CRON] Error in scheduled task", e);
        }
    }

    /**
     * Dynamic scheduling using property placeholder.
     * 
     * Schedule can be configured via application.properties:
     * app.scheduling.data-cleanup-rate=60000  (milliseconds)
     * 
     * Useful for environment-specific schedules.
     */
    @Scheduled(fixedRateString = "${app.scheduling.data-cleanup-rate:60000}", 
               initialDelay = 15000)
    public void configurableScheduledTask() {
        String time = LocalDateTime.now().format(formatter);
        String threadName = Thread.currentThread().getName();
        
        log.info("[CONFIGURABLE] Data cleanup task at {} on thread: {}", time, threadName);
        
        try {
            // Simulate cleanup work
            Thread.sleep(500);
            log.info("[CONFIGURABLE] Cleanup completed");
        } catch (Exception e) {
            log.error("[CONFIGURABLE] Error in cleanup task", e);
        }
    }

    /**
     * Demonstrates a scheduled task that could potentially run long.
     * 
     * Best Practice: If task might take longer than the interval,
     * consider using @Async or check if previous execution is still running.
     */
    @Scheduled(fixedRate = 8000, initialDelay = 20000)
    public void potentiallyLongRunningTask() {
        String time = LocalDateTime.now().format(formatter);
        String threadName = Thread.currentThread().getName();
        
        log.info("[LONG-RUNNING] Starting at {} on thread: {}", time, threadName);
        
        try {
            // Simulate work that might take long
            for (int i = 1; i <= 3; i++) {
                Thread.sleep(2000);
                log.info("[LONG-RUNNING] Progress: {}/3", i);
            }
            
            log.info("[LONG-RUNNING] Completed successfully");
        } catch (Exception e) {
            log.error("[LONG-RUNNING] Error in task", e);
        }
    }

    /**
     * Get execution statistics for monitoring.
     * 
     * @return Statistics string
     */
    public String getExecutionStats() {
        return String.format(
            "Scheduled Task Execution Stats:%n" +
            "  Fixed Rate:  %d executions%n" +
            "  Fixed Delay: %d executions%n" +
            "  Cron:        %d executions",
            fixedRateCounter.get(),
            fixedDelayCounter.get(),
            cronCounter.get()
        );
    }

    /**
     * Reset all counters (for testing).
     */
    public void resetCounters() {
        fixedRateCounter.set(0);
        fixedDelayCounter.set(0);
        cronCounter.set(0);
        log.info("All scheduled task counters reset");
    }
}

