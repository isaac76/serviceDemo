package com.example.servicedemo.controller;

import com.example.servicedemo.model.User;
import com.example.servicedemo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

/**
 * REST Controller for User operations.
 * 
 * Key Controller Annotations:
 * 
 * @RestController - Combines @Controller and @ResponseBody
 *   - Marks class as a controller where every method returns a domain object instead of a view
 *   - Automatically serializes return objects to JSON/XML
 * 
 * @RequestMapping - Maps HTTP requests to handler methods
 *   - Can be applied at class level (base path) and method level (specific endpoints)
 *   - Supports path variables, request parameters, headers, etc.
 * 
 * @Tag - OpenAPI/Swagger annotation
 *   - Groups endpoints under a tag in Swagger UI
 *   - Provides description for the controller
 * 
 * Notes:
 * - @RestController vs @Controller: @RestController = @Controller + @ResponseBody
 * - @RequestBody deserializes JSON request body to Java object
 * - @PathVariable extracts values from URI path
 * - @RequestParam extracts query parameters from URL
 */
@Slf4j
@RestController
@RequestMapping("/api/users")  // Base path for all endpoints in this controller
@Tag(name = "User Management", description = "APIs for managing users")
public class UserController {

    private final UserService userService;

    /**
     * Constructor injection of UserService.
     * Spring automatically injects the service bean.
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET endpoint - Retrieve user by ID (SYNCHRONOUS).
     * 
     * This version fetches data SEQUENTIALLY from multiple sources.
     * Performance: ~1200ms (500ms + 300ms + 400ms)
     * 
     * Thread Behavior:
     * - Blocks the servlet request thread during all I/O operations
     * - Simple but slower when multiple data sources are involved
     * 
     * URL: GET http://localhost:8080/api/users/123
     * 
     * @param id User ID from the URL path
     * @return User object with complete data
     */
    @Operation(summary = "Get user by ID (Sync)", 
               description = "Fetches user data SEQUENTIALLY from multiple sources. Takes ~1200ms.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found",
                    content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(
            @Parameter(description = "ID of user to retrieve", required = true, example = "1")
            @PathVariable Long id) {
        log.info("[CONTROLLER] Received SYNC request for userId: {}", id);
        // Calls service which fetches data sequentially
        User user = userService.getUserSync(id);
        log.info("[CONTROLLER] Returning SYNC response for userId: {}", id);
        return ResponseEntity.ok(user);
    }

    /**
     * GET endpoint (ASYNC) - Retrieve user by ID using parallel data fetching.
     * 
     * This version fetches data IN PARALLEL from multiple sources.
     * Performance: ~500ms (max of 500ms, 300ms, 400ms)
     * 
     * Key Benefits:
     * 1. FASTER: 2.4x faster than sync version (500ms vs 1200ms)
     * 2. SCALABLE: Servlet thread freed immediately, can handle more requests
     * 3. EFFICIENT: Multiple I/O operations run simultaneously
     * 
     * Thread Behavior:
     * - Servlet thread freed immediately (returns CompletableFuture)
     * - Service fetches data in parallel using virtual threads
     * - Spring waits for CompletableFuture to complete, then sends response
     * 
     * Real-world Use Cases:
     * - Aggregating data from multiple microservices
     * - Fetching from multiple database tables
     * - Combining API responses from different services
     * - Any scenario with independent I/O operations
     * 
     * Client Perspective:
     * - IDENTICAL to sync version - same HTTP request/response
     * - Client code doesn't change
     * - Response is ~2.4x faster
     * 
     * URL: GET http://localhost:8080/api/users/async/123
     * 
     * @param id User ID from the URL path
     * @return CompletableFuture that resolves to User object with complete data
     */
    @Operation(summary = "Get user by ID (Async)", 
               description = "Fetches user data IN PARALLEL from multiple sources using virtual threads. " +
                           "Takes ~500ms (2.4x faster than sync version). Client behavior identical to sync.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found",
                    content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/async/{id}")
    public CompletableFuture<ResponseEntity<User>> getUserByIdAsync(
            @Parameter(description = "ID of user to retrieve", required = true, example = "1")
            @PathVariable Long id) {
        log.info("[CONTROLLER] Received ASYNC request for userId: {}", id);
        // Service returns CompletableFuture - data fetched in parallel
        // Servlet thread is freed immediately
        return userService.getUserAsync(id)
            .thenApply(user -> {
                log.info("[CONTROLLER] Returning ASYNC response for userId: {}", id);
                return ResponseEntity.ok(user);
            });
    }

    /**
     * POST endpoint - Create a new user.
     * 
     * @PostMapping - Shortcut for @RequestMapping(method = RequestMethod.POST)
     * - Maps HTTP POST requests to this method
     * 
     * @RequestBody - Deserializes HTTP request body (JSON) to Java object
     * - Requires a JSON payload in the request body
     * - Spring uses Jackson library for JSON conversion
     * 
     * URL: POST http://localhost:8080/api/users
     * Request Body: { "name": "John", "email": "john@example.com" }
     * 
     * @param userData JSON payload containing user data
     * @return Created user with 201 status code
     */
    @Operation(summary = "Create new user", description = "Creates a new user in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User successfully created",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<String> createUser(
            @Parameter(description = "User data to create", required = true)
            @RequestBody String userData) {
        // TODO: Implement service layer call to save user
        // TODO: Replace String with actual User DTO/Entity
        
        // ResponseEntity.status() allows custom status codes
        return ResponseEntity
                .status(HttpStatus.CREATED)  // Returns 201 CREATED
                .body("User created: " + userData);
    }

    /*
     * COMMON HTTP STATUS CODES (Reference):
     * 
     * 2xx Success:
     * - 200 OK: Request succeeded
     * - 201 CREATED: Resource successfully created
     * - 204 NO CONTENT: Success but no content to return
     * 
     * 4xx Client Errors:
     * - 400 BAD REQUEST: Invalid request format/data
     * - 401 UNAUTHORIZED: Authentication required
     * - 403 FORBIDDEN: Authenticated but not authorized
     * - 404 NOT FOUND: Resource doesn't exist
     * 
     * 5xx Server Errors:
     * - 500 INTERNAL SERVER ERROR: Generic server error
     * - 503 SERVICE UNAVAILABLE: Server temporarily unavailable
     */
}
