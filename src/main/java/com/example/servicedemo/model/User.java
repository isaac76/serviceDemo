package com.example.servicedemo.model;

/**
 * User domain model - represents aggregated user data from multiple sources.
 * 
 * This combines data from:
 * - User Profile (basic info)
 * - User Preferences (settings)
 * - User Activity (recent activity)
 * 
 * In a real application, this data might come from:
 * - Different database tables
 * - Different microservices
 * - External APIs
 * - Cache + database combinations
 * 
 * Notes:
 * - This is a simple POJO (Plain Old Java Object)
 * - Could use @Data from Lombok to reduce boilerplate
 * - In production, might use separate DTOs for request/response
 */
public class User {
    private Long id;
    private String name;
    private String email;
    private String preferences;
    private String recentActivity;

    public User() {
    }

    public User(Long id, String name, String email, String preferences, String recentActivity) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.preferences = preferences;
        this.recentActivity = recentActivity;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPreferences() {
        return preferences;
    }

    public void setPreferences(String preferences) {
        this.preferences = preferences;
    }

    public String getRecentActivity() {
        return recentActivity;
    }

    public void setRecentActivity(String recentActivity) {
        this.recentActivity = recentActivity;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", preferences='" + preferences + '\'' +
                ", recentActivity='" + recentActivity + '\'' +
                '}';
    }
}
