package com.chatapp.chat_application.domain.valueobject;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.io.Serializable;
import java.util.UUID;

/**
 * ConversationId Value Object
 * Represents a unique identifier for a conversation
 */
@Getter
@EqualsAndHashCode
public class ConversationId implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private final String value;
    
    private ConversationId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("ConversationId cannot be null or empty");
        }
        this.value = value;
    }
    
    /**
     * Creates a new ConversationId from a string value
     */
    public static ConversationId of(String value) {
        return new ConversationId(value);
    }
    
    /**
     * Generates a new unique ConversationId
     */
    public static ConversationId generate() {
        return new ConversationId(UUID.randomUUID().toString());
    }
    
    /**
     * Creates ConversationId for private chat between two users
     */
    public static ConversationId forPrivateChat(String userId1, String userId2) {
        if (userId1 == null || userId2 == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }
        
        // Sort to ensure consistency regardless of order
        String sortedIds = userId1.compareTo(userId2) < 0 
                ? userId1 + "_" + userId2 
                : userId2 + "_" + userId1;
        
        return new ConversationId("private_" + sortedIds);
    }
    
    /**
     * Validates if the string is a valid ConversationId format
     */
    public static boolean isValid(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    @Override
    public String toString() {
        return value;
    }
}