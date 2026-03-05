package com.chatapp.chat_application.domain.model.conversation;

/**
 * ConversationType Enum
 * Represents the type of conversation
 */
public enum ConversationType {
    
    /**
     * Private conversation between two users
     */
    PRIVATE("Private", "One-on-one conversation"),
    
    /**
     * Group conversation with multiple users
     */
    GROUP("Group", "Group conversation"),
    
    /**
     * Channel - broadcast to many users
     */
    CHANNEL("Channel", "Broadcast channel");
    
    private final String displayName;
    private final String description;
    
    ConversationType(String displayName, String description) {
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
     * Checks if conversation is private
     */
    public boolean isPrivate() {
        return this == PRIVATE;
    }
    
    /**
     * Checks if conversation is group
     */
    public boolean isGroup() {
        return this == GROUP;
    }
    
    /**
     * Checks if conversation is channel
     */
    public boolean isChannel() {
        return this == CHANNEL;
    }
    
    /**
     * Gets minimum required participants for this type
     */
    public int getMinimumParticipants() {
        return switch (this) {
            case PRIVATE -> 2;
            case GROUP -> 2;
            case CHANNEL -> 1;
        };
    }
    
    /**
     * Gets maximum allowed participants for this type (0 = unlimited)
     */
    public int getMaximumParticipants() {
        return switch (this) {
            case PRIVATE -> 2;
            case GROUP -> 256;
            case CHANNEL -> 0;
        };
    }
    
    /**
     * Gets ConversationType from string value
     */
    public static ConversationType fromString(String type) {
        if (type == null) {
            return PRIVATE;
        }
        try {
            return ConversationType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            return PRIVATE;
        }
    }
}
