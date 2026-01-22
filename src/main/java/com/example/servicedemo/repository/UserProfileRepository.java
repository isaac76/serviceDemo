package com.example.servicedemo.repository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * Simulates a repository that fetches user profile data.
 * 
 * @Repository - Spring stereotype annotation
 *   - Marks this as a Data Access Object (DAO)
 *   - Enables exception translation (SQLException -> DataAccessException)
 *   - Discovered by component scanning
 *   - Registered as a Spring bean (singleton by default)
 * 
 * In a real application, this would:
 *   - Use @Autowired EntityManager or JdbcTemplate
 *   - Extend JpaRepository<User, Long>
 *   - Execute SQL queries
 *   - Handle database connections
 * 
 * Here we simulate I/O latency with Thread.sleep()
 * to demonstrate the benefits of async processing.
 */
@Slf4j
@Repository
public class UserProfileRepository {

    /**
     * Simulates fetching basic profile data from a database.
     * 
     * Thread.sleep(500) simulates network/database latency.
     * In production: SELECT name, email FROM users WHERE id = ?
     * 
     * @param userId User ID to fetch
     * @return Profile data as a formatted string
     */
    public String fetchProfile(Long userId) {
        log.info("  [REPOSITORY] ProfileRepository.fetchProfile() - START for userId: {} on thread: {}", 
                userId, Thread.currentThread());
        try {
            // Simulate database query latency (500ms)
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Profile fetch interrupted", e);
        }
        log.info("  [REPOSITORY] ProfileRepository.fetchProfile() - END for userId: {}", userId);
        
        // Simulated data - in production, this would be from DB
        return "Profile[name=User" + userId + ", email=user" + userId + "@example.com]";
    }
}
