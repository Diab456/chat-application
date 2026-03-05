package com.chatapp.chat_application.domain.model.message;

/**
 * MessageStatus Enum
 * Represents the delivery and read status of a message
 */
public enum MessageStatus {
    
    /**
     * Message has been sent but not yet delivered
     */
    SENT("Sent", "Message has been sent"),
    
    /**
     * Message has been delivered to the recipient
     */
    DELIVERED("Delivered", "Message has been delivered"),
    
    /**
     * Message has been read by the recipient
     */
    READ("Read", "Message has been read"),
    
    /**
     * Message sending failed
     */
    FAILED("Failed", "Message sending failed"),
    
    /**
     * Message is pending (in queue)
     */
    PENDING("Pending", "Message is pending");
    
    private final String displayName;
    private final String description;
    
    MessageStatus(String displayName, String description) {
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
     * Checks if message is successfully delivered
     */
    public boolean isDelivered() {
        return this == DELIVERED || this == READ;
    }
    
    /**
     * Checks if message is read
     */
    public boolean isRead() {
        return this == READ;
    }
    
    /**
     * Checks if message sending failed
     */
    public boolean isFailed() {
        return this == FAILED;
    }
    
    /**
     * Checks if message is pending
     */
    public boolean isPending() {
        return this == PENDING || this == SENT;
    }
    
    /**
     * Gets MessageStatus from string value
     */
    public static MessageStatus fromString(String status) {
        if (status == null) {
            return PENDING;
        }
        try {
            return MessageStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return PENDING;
        }
    }
    
    /**
     * Gets the next logical status in the message lifecycle
     */
    public MessageStatus nextStatus() {
        return switch (this) {
            case PENDING -> SENT;
            case SENT -> DELIVERED;
            case DELIVERED -> READ;
            default -> this;
        };
    }
}