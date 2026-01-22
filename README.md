# Service Demo

Spring Boot reference project demonstrating modern Java async patterns with virtual threads.

## Overview

This project showcases:
- **Synchronous vs Asynchronous** endpoint implementations
- **Virtual Threads** (Java 21 Project Loom) for efficient concurrency
- **CompletableFuture** for parallel I/O operations
- **OpenAPI/Swagger** documentation
- **Lombok** for clean code with `@Slf4j` logging

## Tech Stack

- Java 21.0.9
- Spring Boot 3.2.1
- Maven
- H2 Database (in-memory)
- SpringDoc OpenAPI (Swagger UI)

## Build & Run

### Prerequisites
- Java 21 or higher
- Maven 3.6+

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

Application starts on **http://localhost:8080**

## API Endpoints

### Synchronous (Sequential)
```bash
GET http://localhost:8080/api/users/1
# Response time: ~1200ms (500ms + 300ms + 400ms)
```

### Asynchronous (Parallel)
```bash
GET http://localhost:8080/api/users/async/1
# Response time: ~500ms (max of 500ms, 300ms, 400ms)
# 2.4x faster!
```

### Swagger UI
```
http://localhost:8080/swagger-ui.html
```

### H2 Console
```
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:testdb
Username: sa
Password: (blank)
```

## Performance Comparison

The project simulates fetching user data from three repositories with different latencies:
- Profile: 500ms
- Preferences: 300ms
- Activity: 400ms

**Synchronous endpoint**: Fetches sequentially (total: ~1200ms)  
**Asynchronous endpoint**: Fetches in parallel using virtual threads (total: ~500ms)

Check application logs to see thread execution and timing details.