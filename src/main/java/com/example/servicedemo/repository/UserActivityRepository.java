package com.example.servicedemo.repository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * Simulates a repository that fetches user activity data.
 * 
 * This might represent:
 *   - An analytics database query
 *   - A call to an activity tracking service
 *   - A time-series database lookup (InfluxDB, TimescaleDB)
 *   - An Elasticsearch query for recent events
 */
@Slf4j
@Repository
public class UserActivityRepository {

    /**
     * Simulates fetching recent user activity.
     * 
     * Thread.sleep(400) simulates I/O latency.
     * Could represent: External REST API call or complex analytics query
     * 
     * @param userId User ID to fetch activity for
     * @return Activity data as a formatted string
     */
    public String fetchRecentActivity(Long userId) {
        log.info("  [REPOSITORY] ActivityRepository.fetchRecentActivity() - START for userId: {} on thread: {}", 
                userId, Thread.currentThread());
        try {
            // Simulate I/O latency (400ms)
            Thread.sleep(400);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Activity fetch interrupted", e);
        }
        log.info("  [REPOSITORY] ActivityRepository.fetchRecentActivity() - END for userId: {}", userId);
        
        // Simulated data
        return "RecentActivity[lastLogin=2026-01-21, actionsToday=5]";
    }
}
