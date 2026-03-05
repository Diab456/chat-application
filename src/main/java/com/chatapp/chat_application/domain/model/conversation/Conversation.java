package com.chatapp.chat_application.domain.model.conversation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.chatapp.chat_application.domain.model.message.Message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Conversation Domain Model
 * Represents a conversation between users with core business logic
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
    
    private String id;
    private ConversationType type;
    private List<String> participants;
    private String groupName;
    private String groupAvatar;
    private String groupDescription;
    private String createdBy;
    @Builder.Default
    private Map<String, Integer> unreadCount = new HashMap<>();
    private Message lastMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean archived;
    private boolean muted;
    
    // Business Logic Methods
    
    public void addParticipant(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (this.participants == null) {
            this.participants = new ArrayList<>();
        }
        if (!this.participants.contains(userId)) {
            this.participants.add(userId);
            this.updatedAt = LocalDateTime.now();
            
            if (this.unreadCount == null) {
                this.unreadCount = new HashMap<>();
            }
            this.unreadCount.put(userId, 0);
        }
    }
    
    public void removeParticipant(String userId) {
        if (this.participants != null) {
            this.participants.remove(userId);
            this.updatedAt = LocalDateTime.now();
            
            if (this.unreadCount != null) {
                this.unreadCount.remove(userId);
            }
        }
    }
    
    public boolean hasParticipant(String userId) {
        return this.participants != null && this.participants.contains(userId);
    }
    
    public int getParticipantCount() {
        return this.participants != null ? this.participants.size() : 0;
    }
    
    /**
     * Updates the last message in the conversation
     */
    public void updateLastMessage(Message message) {
        this.lastMessage = message;
        this.updatedAt = LocalDateTime.now();
        
        if (this.unreadCount == null) {
            this.unreadCount = new HashMap<>();
        }
        
        if (this.participants != null) {
            for (String participantId : this.participants) {
                if (!participantId.equals(message.getSenderId())) {
                    // حل تحذير Null type safety: باستخدام Integer بدلاً من int في الـ BiFunction
                    this.unreadCount.merge(participantId, 1, (Integer oldVal, Integer newVal) -> oldVal + newVal);
                }
            }
        }
    }
    
    public void markAsRead(String userId) {
        if (this.unreadCount != null) {
            this.unreadCount.put(userId, 0);
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    public int getUnreadCountForUser(String userId) {
        if (this.unreadCount == null) {
            return 0;
        }
        return this.unreadCount.getOrDefault(userId, 0);
    }
    
    public void archive() {
        this.archived = true;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void unarchive() {
        this.archived = false;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void mute() {
        this.muted = true;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void unmute() {
        this.muted = false;
        this.updatedAt = LocalDateTime.now();
    }
    
    public boolean isGroupChat() {
        return this.type == ConversationType.GROUP;
    }
    
    public boolean isPrivateChat() {
        return this.type == ConversationType.PRIVATE;
    }
    
    public void updateGroupInfo(String name, String avatar, String description) {
        if (this.type != ConversationType.GROUP) {
            throw new IllegalStateException("Only group conversations can update group info");
        }
        
        if (name != null && !name.trim().isEmpty()) {
            this.groupName = name;
        }
        if (avatar != null && !avatar.trim().isEmpty()) {
            this.groupAvatar = avatar;
        }
        if (description != null) {
            this.groupDescription = description;
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getOtherParticipant(String currentUserId) {
        if (this.type != ConversationType.PRIVATE || this.participants == null || this.participants.size() != 2) {
            return null;
        }
        
        return this.participants.stream()
                .filter(p -> !p.equals(currentUserId))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Validates conversation data
     */
    public boolean isValid() {
        if (type == null || participants == null || participants.isEmpty()) {
            return false;
        }
        
        if (type == ConversationType.PRIVATE) {
            return participants.size() == 2; // حل تحذير redundant if statement
        }
        
        if (type == ConversationType.GROUP) {
            return participants.size() >= 2; // حل تحذير redundant if statement
        }
        
        return true;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Conversation that = (Conversation) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}