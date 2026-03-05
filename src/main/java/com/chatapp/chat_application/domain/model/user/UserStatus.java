package com.chatapp.chat_application.domain.model.user;

/**
 * UserStatus Enum
 * Represents the different status states a user can have
 */
public enum UserStatus {
    
    /**
     * User is currently online and active
     */
    ONLINE("Online", "User is currently active"),
    
    /**
     * User is offline and not connected
     */
    OFFLINE("Offline", "User is not connected"),
    
    /**
     * User is away from keyboard/device
     */
    AWAY("Away", "User is away"),
    
    /**
     * User is busy and should not be disturbed
     */
    BUSY("Busy", "User is busy"),
    
    /**
     * User has set do not disturb mode
     */
    DO_NOT_DISTURB("Do Not Disturb", "User does not want to be disturbed");
    
    private final String displayName;
    private final String description;
    
    UserStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Checks if the status indicates user is available for chat
     */
    public boolean isAvailable() {
        return this == ONLINE;
    }
    
    /**
     * Checks if the status indicates user is not available
     */
    public boolean isUnavailable() {
        return this == OFFLINE || this == BUSY || this == DO_NOT_DISTURB;
    }
    
    /**
     * Gets UserStatus from string value
     */
    public static UserStatus fromString(String status) {
        if (status == null) {
            return OFFLINE;
        }
        try {
            return UserStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return OFFLINE;
        }
    }
}