package com.example.servicedemo.repository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * Simulates a repository that fetches user preferences/settings.
 * 
 * This might represent:
 *   - Settings stored in a separate database table
 *   - A different microservice call
 *   - A Redis cache lookup
 *   - A configuration service API call
 */
@Slf4j
@Repository
public class UserPreferencesRepository {

    /**
     * Simulates fetching user preferences.
     * 
     * Thread.sleep(300) simulates I/O latency.
     * Could represent: SELECT theme, language FROM preferences WHERE user_id = ?
     * 
     * @param userId User ID to fetch preferences for
     * @return Preferences data as a formatted string
     */
    public String fetchPreferences(Long userId) {
        log.info("  [REPOSITORY] PreferencesRepository.fetchPreferences() - START for userId: {} on thread: {}", 
                userId, Thread.currentThread());
        try {
            // Simulate I/O latency (300ms)
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Preferences fetch interrupted", e);
        }
        log.info("  [REPOSITORY] PreferencesRepository.fetchPreferences() - END for userId: {}", userId);
        
        // Simulated data
        return "Preferences[theme=dark, notifications=enabled]";
    }
}
