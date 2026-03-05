package com.chatapp.chat_application.domain.valueobject;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.io.Serializable;
import java.util.UUID;

/**
 * UserId Value Object
 * Represents a unique identifier for a user
 */
@Getter
@EqualsAndHashCode
public class UserId implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private final String value;
    
    private UserId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("UserId cannot be null or empty");
        }
        this.value = value;
    }
    
    /**
     * Creates a new UserId from a string value
     */
    public static UserId of(String value) {
        return new UserId(value);
    }
    
    /**
     * Generates a new unique UserId
     */
    public static UserId generate() {
        return new UserId(UUID.randomUUID().toString());
    }
    
    /**
     * Creates UserId from username with prefix
     */
    public static UserId fromUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        String sanitized = username.toLowerCase().replaceAll("[^a-z0-9_]", "");
        return new UserId("user_" + sanitized + "_" + UUID.randomUUID().toString().substring(0, 8));
    }
    
    /**
     * Validates if the string is a valid UserId format
     */
    public static boolean isValid(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    /**
     * Checks if this is a system user ID
     */
    public boolean isSystem() {
        return value.startsWith("system_");
    }
    
    /**
     * Creates a system UserId
     */
    public static UserId system() {
        return new UserId("system_" + UUID.randomUUID().toString());
    }
    
    @Override
    public String toString() {
        return value;
    }
}
