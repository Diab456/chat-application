package com.chatapp.chat_application.infrastructure.persistence.document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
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
@Document(collection = "group_chats")
public class GroupChatDocument {
    
    @Id
    private String id;
    
    @Indexed
    private String conversationId;
    
    private String name;
    private String description;
    private String avatar;
    private String createdBy;
    private List<String> adminIds;
    private List<String> memberIds;
    private Map<String, LocalDateTime> joinedAt;
    private int maxMembers;
    private boolean allowMemberAddOthers;
    private boolean allowMemberEditInfo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}