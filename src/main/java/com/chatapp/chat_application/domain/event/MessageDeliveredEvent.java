package com.chatapp.chat_application.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * MessageDeliveredEvent
 * Domain event triggered when a message is delivered to recipient
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDeliveredEvent {
    
    private String eventId;
    private String messageId;
    private String conversationId;
    private String senderId;
    private String recipientId;
    private LocalDateTime deliveredAt;
    private LocalDateTime occurredAt;
    
    public static MessageDeliveredEvent create(String messageId, String conversationId,
                                              String senderId, String recipientId) {
        return MessageDeliveredEvent.builder()
                .eventId(java.util.UUID.randomUUID().toString())
                .messageId(messageId)
                .conversationId(conversationId)
                .senderId(senderId)
                .recipientId(recipientId)
                .deliveredAt(LocalDateTime.now())
                .occurredAt(LocalDateTime.now())
                .build();
    }
}