package com.chatapp.chat_application.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * UserTypingEvent
 * Domain event triggered when a user is typing in a conversation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTypingEvent {
    
    private String eventId;
    private String userId;
    private String conversationId;
    private boolean isTyping;
    private LocalDateTime timestamp;
    private LocalDateTime occurredAt;
    
    public static UserTypingEvent create(String userId, String conversationId, boolean isTyping) {
        return UserTypingEvent.builder()
                .eventId(java.util.UUID.randomUUID().toString())
                .userId(userId)
                .conversationId(conversationId)
                .isTyping(isTyping)
                .timestamp(LocalDateTime.now())
                .occurredAt(LocalDateTime.now())
                .build();
    }
    
    public static UserTypingEvent startTyping(String userId, String conversationId) {
        return create(userId, conversationId, true);
    }
    
    public static UserTypingEvent stopTyping(String userId, String conversationId) {
        return create(userId, conversationId, false);
    }
}