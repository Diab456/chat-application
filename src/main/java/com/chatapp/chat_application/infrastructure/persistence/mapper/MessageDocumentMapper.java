package com.chatapp.chat_application.infrastructure.persistence.mapper;

import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.model.message.MessageStatus;
import com.chatapp.chat_application.domain.model.message.MessageType;
import com.chatapp.chat_application.infrastructure.persistence.document.MessageDocument;

@Component
public class MessageDocumentMapper {
    
    @Nullable
    public MessageDocument toDocument(@Nullable Message message) {
        if (message == null) {
            return null;
        }
        
        return MessageDocument.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .recipientId(message.getRecipientId())
                .content(message.getContent())
                .type(message.getType() != null ? message.getType().name() : null)
                .status(message.getStatus() != null ? message.getStatus().name() : null)
                .metadata(message.getMetadata())
                .createdAt(message.getCreatedAt())
                .updatedAt(message.getUpdatedAt())
                .deliveredAt(message.getDeliveredAt())
                .readAt(message.getReadAt())
                .edited(message.isEdited())
                .editedAt(message.getEditedAt())
                .build();
    }
    
    @Nullable
    public Message toDomain(@Nullable MessageDocument document) {
        if (document == null) {
            return null;
        }
        
        return Message.builder()
                .id(document.getId())
                .conversationId(document.getConversationId())
                .senderId(document.getSenderId())
                .recipientId(document.getRecipientId())
                .content(document.getContent())
                .type(document.getType() != null ? MessageType.fromString(document.getType()) : MessageType.TEXT)
                .status(document.getStatus() != null ? MessageStatus.fromString(document.getStatus()) : MessageStatus.PENDING)
                .metadata(document.getMetadata())
                .createdAt(document.getCreatedAt())
                .updatedAt(document.getUpdatedAt())
                .deliveredAt(document.getDeliveredAt())
                .readAt(document.getReadAt())
                .edited(document.isEdited())
                .editedAt(document.getEditedAt())
                .build();
    }
}