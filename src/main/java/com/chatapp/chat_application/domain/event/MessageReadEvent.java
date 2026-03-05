package com.chatapp.chat_application.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * MessageReadEvent
 * Domain event triggered when a message is read by recipient
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageReadEvent {
    
    private String eventId;
    private String messageId;
    private String conversationId;
    private String senderId;
    private String recipientId;
    private LocalDateTime readAt;
    private LocalDateTime occurredAt;
    
    public static MessageReadEvent create(String messageId, String conversationId,
                                         String senderId, String recipientId) {
        return MessageReadEvent.builder()
                .eventId(java.util.UUID.randomUUID().toString())
                .messageId(messageId)
                .conversationId(conversationId)
                .senderId(senderId)
                .recipientId(recipientId)
                .readAt(LocalDateTime.now())
                .occurredAt(LocalDateTime.now())
                .build();
    }
}