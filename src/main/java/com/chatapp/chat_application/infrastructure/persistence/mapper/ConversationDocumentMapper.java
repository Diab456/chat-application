package com.chatapp.chat_application.infrastructure.persistence.mapper;

import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.ConversationType;
import com.chatapp.chat_application.infrastructure.persistence.document.ConversationDocument;
import org.springframework.stereotype.Component;

@Component
public class ConversationDocumentMapper {
    
    private final MessageDocumentMapper messageMapper;
    
    public ConversationDocumentMapper(MessageDocumentMapper messageMapper) {
        this.messageMapper = messageMapper;
    }
    
    public ConversationDocument toDocument(Conversation conversation) {
        if (conversation == null) {
            return null;
        }
        
        return ConversationDocument.builder()
                .id(conversation.getId())
                .type(conversation.getType() != null ? conversation.getType().name() : null)
                .participants(conversation.getParticipants())
                .groupName(conversation.getGroupName())
                .groupAvatar(conversation.getGroupAvatar())
                .groupDescription(conversation.getGroupDescription())
                .createdBy(conversation.getCreatedBy())
                .unreadCount(conversation.getUnreadCount())
                .lastMessage(messageMapper.toDocument(conversation.getLastMessage()))
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .archived(conversation.isArchived())
                .muted(conversation.isMuted())
                .build();
    }
    
    public Conversation toDomain(ConversationDocument document) {
        if (document == null) {
            return null;
        }
        
        return Conversation.builder()
                .id(document.getId())
                .type(document.getType() != null ? ConversationType.fromString(document.getType()) : ConversationType.PRIVATE)
                .participants(document.getParticipants())
                .groupName(document.getGroupName())
                .groupAvatar(document.getGroupAvatar())
                .groupDescription(document.getGroupDescription())
                .createdBy(document.getCreatedBy())
                .unreadCount(document.getUnreadCount())
                .lastMessage(messageMapper.toDomain(document.getLastMessage()))
                .createdAt(document.getCreatedAt())
                .updatedAt(document.getUpdatedAt())
                .archived(document.isArchived())
                .muted(document.isMuted())
                .build();
    }
}