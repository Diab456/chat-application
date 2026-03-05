package com.chatapp.chat_application.infrastructure.persistence.document;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "messages")
@CompoundIndex(name = "conversation_created_idx", def = "{'conversationId': 1, 'createdAt': -1}")
@CompoundIndex(name = "conversation_status_idx", def = "{'conversationId': 1, 'status': 1}")
public class MessageDocument {
    
    @Id
    private String id;
    
    @Indexed
    private String conversationId;
    
    @Indexed
    private String senderId;
    
    @Indexed
    private String recipientId;
    
    private String content;
    private String type;
    private String status;
    private Map<String, Object> metadata;
    
    @Indexed
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
    private boolean edited;
    private LocalDateTime editedAt;
}