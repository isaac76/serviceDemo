package com.example.servicedemo;

import com.example.servicedemo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Spring Boot application.
 * 
 * @SpringBootTest - Loads full application context for integration testing
 * - webEnvironment = RANDOM_PORT: Starts embedded server on random port
 * - Loads all beans and configurations
 * - TestRestTemplate available for making HTTP requests
 * 
 * Integration vs Unit Tests:
 * - Integration: Tests entire stack (controller → service → repositories)
 * - Unit: Tests single class in isolation with mocks
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ServiceDemoApplicationTests {

    /**
     * TestRestTemplate - Convenient for integration testing REST endpoints
     * - Automatically configured with random port
     * - Simplified API compared to RestTemplate
     * - Built-in support for testing REST services
     */
    @Autowired
    private TestRestTemplate restTemplate;

    /**
     * Verifies that the application context loads successfully.
     * If this fails, there's a configuration issue preventing startup.
     */
    @Test
    void contextLoads() {
        // This test passes if the application context loads without errors
    }

    /**
     * Tests the synchronous endpoint: GET /api/users/{id}
     * 
     * Expectations:
     * - Returns 200 OK status
     * - Response body contains User object
     * - Takes ~1200ms (sequential repository calls: 500ms + 300ms + 400ms)
     * - User data is populated from simulated repositories
     */
    @Test
    void testGetUserByIdSync() {
        // Arrange
        Long userId = 1L;
        long startTime = System.currentTimeMillis();
        
        // Act
        ResponseEntity<User> response = restTemplate.getForEntity(
            "/api/users/" + userId, 
            User.class
        );
        long duration = System.currentTimeMillis() - startTime;
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(userId);
        assertThat(response.getBody().getName()).isEqualTo("User " + userId);
        assertThat(response.getBody().getEmail()).contains("user" + userId + "@example.com");
        
        // Verify sequential execution took ~1200ms (allow ±200ms margin)
        assertThat(duration).isGreaterThan(1000).isLessThan(1400);
        
        System.out.println("Sync endpoint took: " + duration + "ms (expected ~1200ms)");
    }

    /**
     * Tests the asynchronous endpoint: GET /api/users/async/{id}
     * 
     * Expectations:
     * - Returns 200 OK status
     * - Response body contains User object (same data as sync)
     * - Takes ~500ms (parallel repository calls: max(500ms, 300ms, 400ms))
     * - Demonstrates 2.4x performance improvement over sync version
     */
    @Test
    void testGetUserByIdAsync() {
        // Arrange
        Long userId = 2L;
        long startTime = System.currentTimeMillis();
        
        // Act
        ResponseEntity<User> response = restTemplate.getForEntity(
            "/api/users/async/" + userId, 
            User.class
        );
        long duration = System.currentTimeMillis() - startTime;
        
        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(userId);
        assertThat(response.getBody().getName()).isEqualTo("User " + userId);
        assertThat(response.getBody().getEmail()).contains("user" + userId + "@example.com");
        
        // Verify parallel execution took ~500ms (allow ±200ms margin)
        assertThat(duration).isGreaterThan(400).isLessThan(700);
        
        System.out.println("Async endpoint took: " + duration + "ms (expected ~500ms)");
    }

    /**
     * Tests that async endpoint is significantly faster than sync.
     * 
     * Performance comparison test:
     * - Sync: ~1200ms (sequential)
     * - Async: ~500ms (parallel)
     * - Expected improvement: 2.4x
     */
    @Test
    void testAsyncIsFasterThanSync() {
        Long userId = 3L;
        
        // Measure sync endpoint
        long syncStart = System.currentTimeMillis();
        restTemplate.getForEntity("/api/users/" + userId, User.class);
        long syncDuration = System.currentTimeMillis() - syncStart;
        
        // Measure async endpoint
        long asyncStart = System.currentTimeMillis();
        restTemplate.getForEntity("/api/users/async/" + userId, User.class);
        long asyncDuration = System.currentTimeMillis() - asyncStart;
        
        // Assert async is at least 1.5x faster (conservative to avoid flakiness)
        assertThat(asyncDuration).isLessThan((long) (syncDuration / 1.5));
        
        System.out.println("Performance comparison:");
        System.out.println("  Sync:  " + syncDuration + "ms");
        System.out.println("  Async: " + asyncDuration + "ms");
        System.out.println("  Speedup: " + String.format("%.1fx", (double) syncDuration / asyncDuration));
    }

    /**
     * Tests that both endpoints return consistent data.
     * 
     * Verifies:
     * - Same userId returns same user data
     * - Both endpoints use same service logic
     * - Only difference is execution strategy (sequential vs parallel)
     */
    @Test
    void testSyncAndAsyncReturnSameData() {
        Long userId = 4L;
        
        // Call both endpoints
        ResponseEntity<User> syncResponse = restTemplate.getForEntity(
            "/api/users/" + userId, User.class
        );
        ResponseEntity<User> asyncResponse = restTemplate.getForEntity(
            "/api/users/async/" + userId, User.class
        );
        
        // Assert both return same data
        assertThat(syncResponse.getBody()).isNotNull();
        assertThat(asyncResponse.getBody()).isNotNull();
        assertThat(syncResponse.getBody().getId()).isEqualTo(asyncResponse.getBody().getId());
        assertThat(syncResponse.getBody().getName()).isEqualTo(asyncResponse.getBody().getName());
        assertThat(syncResponse.getBody().getEmail()).isEqualTo(asyncResponse.getBody().getEmail());
    }

}
