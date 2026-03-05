package com.chatapp.chat_application.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * MessageSentEvent
 * Domain event triggered when a message is sent
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageSentEvent {
    
    private String eventId;
    private String messageId;
    private String conversationId;
    private String senderId;
    private String recipientId;
    private String content;
    private String messageType;
    private LocalDateTime timestamp;
    private LocalDateTime occurredAt;
    
    public static MessageSentEvent create(String messageId, String conversationId, 
                                         String senderId, String recipientId, 
                                         String content, String messageType) {
        return MessageSentEvent.builder()
                .eventId(java.util.UUID.randomUUID().toString())
                .messageId(messageId)
                .conversationId(conversationId)
                .senderId(senderId)
                .recipientId(recipientId)
                .content(content)
                .messageType(messageType)
                .timestamp(LocalDateTime.now())
                .occurredAt(LocalDateTime.now())
                .build();
    }
}