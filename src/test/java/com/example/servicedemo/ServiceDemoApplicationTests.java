package com.example.servicedemo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Basic Spring Boot application context test.
 * 
 * @SpringBootTest - Loads full application context for integration testing
 * - Looks for @SpringBootApplication class
 * - Loads all beans and configurations
 * - Use webEnvironment parameter to configure server (MOCK, RANDOM_PORT, etc.)
 */
@SpringBootTest
class ServiceDemoApplicationTests {

    /**
     * Verifies that the application context loads successfully.
     * If this fails, there's a configuration issue preventing startup.
     */
    @Test
    void contextLoads() {
        // This test passes if the application context loads without errors
    }

}
