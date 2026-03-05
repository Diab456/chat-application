package com.chatapp.chat_application.shared.mapper;

import com.chatapp.chat_application.application.dto.response.message.MessageResponse;
import com.chatapp.chat_application.domain.model.message.Message;
import org.springframework.stereotype.Component;

@Component
public class MessageMapper {
    
    public MessageResponse toResponse(Message message) {
        if (message == null) {
            return null;
        }
        
        return MessageResponse.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .recipientId(message.getRecipientId())
                .content(message.getContent())
                .type(message.getType().name())
                .status(message.getStatus().name())
                .metadata(message.getMetadata())
                .createdAt(message.getCreatedAt())
                .updatedAt(message.getUpdatedAt())
                .deliveredAt(message.getDeliveredAt())
                .readAt(message.getReadAt())
                .edited(message.isEdited())
                .editedAt(message.getEditedAt())
                .build();
    }
}