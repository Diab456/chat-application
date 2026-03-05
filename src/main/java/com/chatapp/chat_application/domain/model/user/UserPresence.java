package com.chatapp.chat_application.domain.model.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * UserPresence Domain Model
 * Represents real-time presence information of a user
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPresence {
    
    private String userId;
    private UserStatus status;
    private String sessionId;
    private LocalDateTime lastHeartbeat;
    private LocalDateTime connectedAt;
    private String ipAddress;
    private String deviceInfo;
    
    /**
     * Updates heartbeat timestamp to indicate user is still active
     */
    public void updateHeartbeat() {
        this.lastHeartbeat = LocalDateTime.now();
    }
    
    /**
     * Checks if the presence is still active based on timeout
     * @param timeoutMinutes timeout duration in minutes
     * @return true if presence is active, false otherwise
     */
    public boolean isActive(long timeoutMinutes) {
        if (lastHeartbeat == null) {
            return false;
        }
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusMinutes(timeoutMinutes);
        return lastHeartbeat.isAfter(timeoutThreshold);
    }
    
    /**
     * Checks if user is currently online
     */
    public boolean isOnline() {
        return status == UserStatus.ONLINE;
    }
    
    /**
     * Marks user as online
     */
    public void markOnline() {
        this.status = UserStatus.ONLINE;
        this.lastHeartbeat = LocalDateTime.now();
    }
    
    /**
     * Marks user as offline
     */
    public void markOffline() {
        this.status = UserStatus.OFFLINE;
        this.lastHeartbeat = LocalDateTime.now();
    }
    
    /**
     * Marks user as away
     */
    public void markAway() {
        this.status = UserStatus.AWAY;
        this.lastHeartbeat = LocalDateTime.now();
    }
    
    /**
     * Gets the duration since last heartbeat in seconds
     */
    public long getSecondsSinceLastHeartbeat() {
        if (lastHeartbeat == null) {
            return Long.MAX_VALUE;
        }
        return java.time.Duration.between(lastHeartbeat, LocalDateTime.now()).getSeconds();
    }
    
    /**
     * Validates presence data
     */
    public boolean isValid() {
        return userId != null && !userId.trim().isEmpty()
                && status != null
                && sessionId != null && !sessionId.trim().isEmpty();
    }
}