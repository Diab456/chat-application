package com.chatapp.chat_application.domain.model.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Message Domain Model
 * Represents a message in the chat application with core business logic
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    
    private String id;
    private String conversationId;
    private String senderId;
    private String recipientId;
    private String content;
    private MessageType type;
    private MessageStatus status;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
    private boolean edited;
    private LocalDateTime editedAt;
    
    // Business Logic Methods
    
    /**
     * Marks the message as delivered
     */
    public void markAsDelivered() {
        if (this.status == MessageStatus.SENT) {
            this.status = MessageStatus.DELIVERED;
            this.deliveredAt = LocalDateTime.now();
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    /**
     * Marks the message as read
     */
    public void markAsRead() {
        if (this.status == MessageStatus.SENT || this.status == MessageStatus.DELIVERED) {
            this.status = MessageStatus.READ;
            this.readAt = LocalDateTime.now();
            if (this.deliveredAt == null) {
                this.deliveredAt = LocalDateTime.now();
            }
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    /**
     * Updates message content (for edit functionality)
     */
    public void updateContent(String newContent) {
        if (newContent == null || newContent.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty");
        }
        if (this.type != MessageType.TEXT) {
            throw new IllegalStateException("Only text messages can be edited");
        }
        this.content = newContent;
        this.edited = true;
        this.editedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Checks if message is delivered
     */
    public boolean isDelivered() {
        return this.status == MessageStatus.DELIVERED || this.status == MessageStatus.READ;
    }
    
    /**
     * Checks if message is read
     */
    public boolean isRead() {
        return this.status == MessageStatus.READ;
    }
    
    /**
     * Checks if message has been edited
     */
    public boolean isEdited() {
        return this.edited;
    }
    
    /**
     * Checks if message is a text message
     */
    public boolean isTextMessage() {
        return this.type == MessageType.TEXT;
    }
    
    /**
     * Checks if message contains file/media
     */
    public boolean hasAttachment() {
        return this.type == MessageType.IMAGE 
            || this.type == MessageType.FILE 
            || this.type == MessageType.VIDEO
            || this.type == MessageType.AUDIO;
    }
    
    /**
     * Adds metadata to the message
     */
    public void addMetadata(String key, Object value) {
        if (this.metadata == null) {
            this.metadata = new HashMap<>();
        }
        this.metadata.put(key, value);
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Gets metadata value by key
     */
    public Object getMetadataValue(String key) {
        return this.metadata != null ? this.metadata.get(key) : null;
    }
    
    /**
     * Validates message data
     */
    public boolean isValid() {
        return conversationId != null && !conversationId.trim().isEmpty()
                && senderId != null && !senderId.trim().isEmpty()
                && content != null && !content.trim().isEmpty()
                && type != null
                && status != null;
    }
    
    /**
     * Checks if the message belongs to a specific user
     */
    public boolean belongsToUser(String userId) {
        return Objects.equals(this.senderId, userId) 
            || Objects.equals(this.recipientId, userId);
    }
    
    /**
     * Checks if the user is the sender of the message
     */
    public boolean isSentBy(String userId) {
        return Objects.equals(this.senderId, userId);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Message message = (Message) o;
        return Objects.equals(id, message.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

