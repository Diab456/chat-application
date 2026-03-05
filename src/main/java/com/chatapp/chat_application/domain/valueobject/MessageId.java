package com.chatapp.chat_application.domain.valueobject;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.io.Serializable;
import java.util.UUID;

/**
 * MessageId Value Object
 * Represents a unique identifier for a message
 */
@Getter
@EqualsAndHashCode
public class MessageId implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private final String value;
    
    private MessageId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("MessageId cannot be null or empty");
        }
        this.value = value;
    }
    
    /**
     * Creates a new MessageId from a string value
     */
    public static MessageId of(String value) {
        return new MessageId(value);
    }
    
    /**
     * Generates a new unique MessageId
     */
    public static MessageId generate() {
        return new MessageId(UUID.randomUUID().toString());
    }
    
    /**
     * Generates MessageId with timestamp prefix for sorting
     */
    public static MessageId generateWithTimestamp() {
        long timestamp = System.currentTimeMillis();
        String uuid = UUID.randomUUID().toString();
        return new MessageId(timestamp + "_" + uuid);
    }
    
    /**
     * Validates if the string is a valid MessageId format
     */
    public static boolean isValid(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    /**
     * Extracts timestamp from MessageId if it was created with timestamp
     */
    public Long extractTimestamp() {
        if (value.contains("_")) {
            try {
                return Long.valueOf(value.substring(0, value.indexOf("_")));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
    
    @Override
    public String toString() {
        return value;
    }
}