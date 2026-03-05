package com.chatapp.chat_application.domain.model.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * User Domain Model
 * Represents a user in the chat application with core business logic
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    private String id;
    private String username;
    private String email;
    private String password;
    private String displayName;
    private String avatar;
    private UserStatus status;
    private LocalDateTime lastSeen;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Business Logic Methods
    
    /**
     * Updates user status and last seen timestamp
     */
    public void updateStatus(UserStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("User status cannot be null");
        }
        this.status = newStatus;
        this.lastSeen = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Marks user as online
     */
    public void goOnline() {
        this.status = UserStatus.ONLINE;
        this.lastSeen = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Marks user as offline
     */
    public void goOffline() {
        this.status = UserStatus.OFFLINE;
        this.lastSeen = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Marks user as away
     */
    public void goAway() {
        this.status = UserStatus.AWAY;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Updates user profile information
     */
    public void updateProfile(String displayName, String avatar) {
        if (displayName != null && !displayName.trim().isEmpty()) {
            this.displayName = displayName;
        }
        if (avatar != null && !avatar.trim().isEmpty()) {
            this.avatar = avatar;
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Checks if user is currently online
     */
    public boolean isOnline() {
        return this.status == UserStatus.ONLINE;
    }
    
    /**
     * Checks if user is currently offline
     */
    public boolean isOffline() {
        return this.status == UserStatus.OFFLINE;
    }
    
    /**
     * Validates user data
     */
    public boolean isValid() {
        return username != null && !username.trim().isEmpty()
                && email != null && !email.trim().isEmpty()
                && password != null && !password.trim().isEmpty();
    }
    
    /**
     * Gets display name or username if display name is not set
     */
    public String getDisplayNameOrUsername() {
        return (displayName != null && !displayName.trim().isEmpty()) 
                ? displayName 
                : username;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id) && 
               Objects.equals(email, user.email);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }
}