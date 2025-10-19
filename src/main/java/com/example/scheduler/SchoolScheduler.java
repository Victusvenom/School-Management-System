package com.example.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Simple scheduled task that runs periodically.
 * You can replace the logic with email notifications,
 * attendance sync, fee reminders, etc.
 */
@Component
public class SchoolScheduler {

    // Runs every 1 minute
    @Scheduled(fixedRate = 60000)
    public void runEveryMinute() {
        System.out.println("[SchoolScheduler] Task executed at: " + LocalDateTime.now());
        // TODO: add your business logic here (e.g., send email, generate report, clear cache, etc.)
    }

    // Example: Run daily at 8 AM
    @Scheduled(cron = "0 0 8 * * ?")
    public void runDailyTask() {
        System.out.println("[SchoolScheduler] Daily morning task executed at: " + LocalDateTime.now());
        // TODO: e.g., send daily attendance summary
    }
}

