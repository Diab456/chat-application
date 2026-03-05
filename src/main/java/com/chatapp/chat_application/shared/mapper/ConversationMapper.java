package com.chatapp.chat_application.shared.mapper;

import com.chatapp.chat_application.application.dto.response.conversation.ConversationResponse;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import org.springframework.stereotype.Component;

@Component
public class ConversationMapper {
    
    public ConversationResponse toResponse(Conversation conversation) {
        if (conversation == null) {
            return null;
        }
        
        return ConversationResponse.builder()
                .id(conversation.getId())
                .type(conversation.getType().name())
                .groupName(conversation.getGroupName())
                .groupAvatar(conversation.getGroupAvatar())
                .groupDescription(conversation.getGroupDescription())
                .createdBy(conversation.getCreatedBy())
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .archived(conversation.isArchived())
                .muted(conversation.isMuted())
                .build();
    }
}