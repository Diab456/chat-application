package com.chatapp.chat_application.infrastructure.persistence.document;

import java.time.LocalDateTime;
import java.util.List;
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
@Document(collection = "conversations")
@CompoundIndex(name = "participants_type_idx", def = "{'participants': 1, 'type': 1}")
public class ConversationDocument {
    
    @Id
    private String id;
    
    @Indexed
    private String type;
    
    @Indexed
    private List<String> participants;
    
    private String groupName;
    private String groupAvatar;
    private String groupDescription;
    private String createdBy;
    private Map<String, Integer> unreadCount;
    private MessageDocument lastMessage;
    
    private LocalDateTime createdAt;
    
    @Indexed
    private LocalDateTime updatedAt;
    
    private boolean archived;
    private boolean muted;
}