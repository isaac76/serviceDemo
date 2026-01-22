package com.example.servicedemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for Spring Boot application.
 * 
 * Key Annotations:
 * 
 * @SpringBootApplication - Meta-annotation that combines:
 *   - @Configuration: Marks class as source of bean definitions
 *   - @EnableAutoConfiguration: Enables Spring Boot's auto-configuration
 *   - @ComponentScan: Enables component scanning in this package and sub-packages
 * 
 * Notes:
 * - This annotation scans for @Component, @Service, @Repository, @Controller in this package
 * - Auto-configuration attempts to configure beans based on classpath dependencies
 * - The main() method uses SpringApplication.run() to bootstrap the application
 */
@SpringBootApplication
public class ServiceDemoApplication {

    /**
     * Main method - entry point of the Spring Boot application.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(ServiceDemoApplication.class, args);
    }

}
