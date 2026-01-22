package com.example.servicedemo.service;

import com.example.servicedemo.model.User;
import com.example.servicedemo.repository.UserActivityRepository;
import com.example.servicedemo.repository.UserPreferencesRepository;
import com.example.servicedemo.repository.UserProfileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Service layer for user operations.
 * 
 * @Service - Spring stereotype annotation
 *   - Marks this as a service layer component
 *   - Contains business logic
 *   - Discovered by component scanning
 *   - Registered as a Spring bean (singleton by default)
 * 
 * Service Layer Pattern:
 *   - Controllers handle HTTP requests/responses
 *   - Services contain business logic
 *   - Repositories handle data access
 * 
 * This service demonstrates:
 *   - Sequential vs parallel data fetching
 *   - How async processing improves performance with multiple I/O operations
 *   - CompletableFuture for parallel execution
 * 
 * Notes:
 *   - Constructor injection is preferred over field injection (@Autowired)
 *   - Final fields ensure immutability
 *   - Dependencies are injected by Spring automatically
 */
@Slf4j
@Service
public class UserService {

    private final UserProfileRepository profileRepository;
    private final UserPreferencesRepository preferencesRepository;
    private final UserActivityRepository activityRepository;

    /**
     * Constructor injection - Spring's recommended approach.
     * 
     * Benefits over @Autowired field injection:
     *   - Immutable dependencies (final fields)
     *   - Easier to test (can pass mocks)
     *   - Makes dependencies explicit
     *   - Prevents NullPointerExceptions
     * 
     * @param profileRepository Repository for user profile data
     * @param preferencesRepository Repository for user preferences
     * @param activityRepository Repository for user activity
     */
    public UserService(UserProfileRepository profileRepository,
                       UserPreferencesRepository preferencesRepository,
                       UserActivityRepository activityRepository) {
        this.profileRepository = profileRepository;
        this.preferencesRepository = preferencesRepository;
        this.activityRepository = activityRepository;
    }

    /**
     * SYNCHRONOUS - Fetches user data SEQUENTIALLY from multiple sources.
     * 
     * Execution Flow:
     *   1. Fetch profile (500ms) - waits
     *   2. Fetch preferences (300ms) - waits
     *   3. Fetch activity (400ms) - waits
     *   Total time: ~1200ms
     * 
     * Each operation blocks until completion.
     * This is simple but slow when you have multiple I/O operations.
     * 
     * Use case: When operations depend on each other's results
     * 
     * @param userId User ID to fetch
     * @return Complete User object with all data
     */
    public User getUserSync(Long userId) {
        log.info("[SYNC] Starting synchronous user fetch for userId: {}", userId);
        long startTime = System.currentTimeMillis();
        
        // Sequential execution - one after another
        String profile = profileRepository.fetchProfile(userId);        // 500ms
        String preferences = preferencesRepository.fetchPreferences(userId);  // 300ms
        String activity = activityRepository.fetchRecentActivity(userId);     // 400ms
        
        // Total time: ~1200ms
        long duration = System.currentTimeMillis() - startTime;
        log.info("[SYNC] Completed synchronous user fetch for userId: {} in {}ms", userId, duration);
        
        return buildUser(userId, profile, preferences, activity);
    }

    /**
     * ASYNCHRONOUS - Fetches user data IN PARALLEL from multiple sources.
     * 
     * Execution Flow:
     *   1. Start all three fetches simultaneously
     *   2. Wait for all to complete (CompletableFuture.allOf())
     *   3. Combine results
     *   Total time: ~500ms (longest operation)
     * 
     * CompletableFuture.supplyAsync():
     *   - Executes the Supplier in a separate thread
     *   - Returns immediately with a "promise"
     *   - Doesn't block the calling thread
     * 
     * CompletableFuture.allOf():
     *   - Waits for all futures to complete
     *   - Returns when the slowest one finishes
     *   - Aggregation point for parallel operations
     * 
     * Performance improvement:
     *   - Sequential: 1200ms
     *   - Parallel: 500ms (2.4x faster!)
     * 
     * Use case: When operations are independent and can run in parallel
     * 
     * @param userId User ID to fetch
     * @return CompletableFuture that resolves to complete User object
     */
    public CompletableFuture<User> getUserAsync(Long userId) {
        log.info("[ASYNC] Starting asynchronous user fetch for userId: {}", userId);
        long startTime = System.currentTimeMillis();
        
        // ============================================================================
        // STEP 1: START THREE PARALLEL OPERATIONS
        // ============================================================================
        // Each supplyAsync() call does THREE things:
        //   1. Creates a new virtual thread (from our configured executor)
        //   2. Starts executing the lambda on that thread immediately
        //   3. Returns IMMEDIATELY with a CompletableFuture "promise"
        //
        // Key Point: These three lines execute in MILLISECONDS, not seconds!
        // The actual I/O work (500ms, 300ms, 400ms) happens IN THE BACKGROUND
        // on separate threads while THIS method continues executing.
        // ============================================================================
        
        // Thread 1: Created and starts executing profileRepository.fetchProfile()
        // Returns immediately (doesn't wait for 500ms to complete)
        CompletableFuture<String> profileFuture = CompletableFuture.supplyAsync(
            () -> profileRepository.fetchProfile(userId)  // Runs on virtual thread #1
        );
        
        // Thread 2: Created and starts executing preferencesRepository.fetchPreferences()
        // Returns immediately (doesn't wait for 300ms to complete)
        CompletableFuture<String> preferencesFuture = CompletableFuture.supplyAsync(
            () -> preferencesRepository.fetchPreferences(userId)  // Runs on virtual thread #2
        );
        
        // Thread 3: Created and starts executing activityRepository.fetchRecentActivity()
        // Returns immediately (doesn't wait for 400ms to complete)
        CompletableFuture<String> activityFuture = CompletableFuture.supplyAsync(
            () -> activityRepository.fetchRecentActivity(userId)  // Runs on virtual thread #3
        );
        
        // At this point (after ~1-2ms):
        // - All three virtual threads are running IN PARALLEL
        // - profileFuture is a "promise" that will contain the profile data when thread #1 finishes
        // - preferencesFuture is a "promise" for preferences data from thread #2
        // - activityFuture is a "promise" for activity data from thread #3
        // - This main thread continues executing (doesn't wait)
        
        // ============================================================================
        // STEP 2: WAIT FOR ALL THREADS TO COMPLETE
        // ============================================================================
        // allOf() creates a NEW CompletableFuture that completes when ALL input futures complete
        // Think of it as: "Wake me up when EVERYONE is done"
        // 
        // Timeline:
        //   t=0ms:    All three threads start
        //   t=300ms:  preferencesFuture completes (shortest: 300ms)
        //   t=400ms:  activityFuture completes (medium: 400ms)
        //   t=500ms:  profileFuture completes (longest: 500ms)
        //   t=500ms:  allOf() future COMPLETES (all three are done)
        // ============================================================================
        
        return CompletableFuture.allOf(profileFuture, preferencesFuture, activityFuture)
            .thenApply(v -> {
                // ============================================================================
                // STEP 3: EXTRACT RESULTS (NO BLOCKING)
                // ============================================================================
                // thenApply() executes AFTER allOf() completes (at t=500ms)
                // 
                // .join() extracts the value from each CompletableFuture
                // Normally .join() would BLOCK until the future completes
                // BUT since allOf() already waited for all of them, they're ALREADY COMPLETE
                // So .join() returns IMMEDIATELY with the cached result (no blocking!)
                // ============================================================================
                
                String profile = profileFuture.join();        // Already done - returns instantly
                String preferences = preferencesFuture.join(); // Already done - returns instantly
                String activity = activityFuture.join();       // Already done - returns instantly
                
                long duration = System.currentTimeMillis() - startTime;
                log.info("[ASYNC] Completed asynchronous user fetch for userId: {} in {}ms", userId, duration);
                
                // Combine all results into User object
                return buildUser(userId, profile, preferences, activity);
            });
        
        // ============================================================================
        // SUMMARY OF THREAD LIFECYCLE:
        // ============================================================================
        // Main Thread:
        //   - Calls getUserAsync()
        //   - Creates 3 virtual threads via supplyAsync() (~1ms each)
        //   - Immediately returns a CompletableFuture to the controller
        //   - Freed up to handle other requests!
        //
        // Virtual Thread #1: Executes fetchProfile() for 500ms
        // Virtual Thread #2: Executes fetchPreferences() for 300ms (finishes first)
        // Virtual Thread #3: Executes fetchRecentActivity() for 400ms
        //
        // After 500ms (when slowest thread finishes):
        //   - allOf() completes
        //   - thenApply() executes on one of the virtual threads
        //   - User object is built and returned
        //   - Spring sends HTTP response to client
        //
        // Total time: ~500ms (vs 1200ms sequential)
        // Threads used: 3 lightweight virtual threads (vs 1 blocking platform thread)
        // ============================================================================
    }

    /**
     * Helper method to build a User object from fetched data.
     * 
     * In production, you might:
     *   - Parse JSON responses
     *   - Map database entities to DTOs
     *   - Apply business rules
     *   - Handle null values
     * 
     * @param userId User ID
     * @param profile Profile data
     * @param preferences Preferences data
     * @param activity Activity data
     * @return Complete User object
     */
    private User buildUser(Long userId, String profile, String preferences, String activity) {
        User user = new User();
        user.setId(userId);
        user.setName("User " + userId);
        user.setEmail("user" + userId + "@example.com");
        user.setPreferences(preferences);
        user.setRecentActivity(activity);
        return user;
    }
}
