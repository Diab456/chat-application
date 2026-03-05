package com.chatapp.chat_application.domain.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.model.message.MessageStatus;
import com.chatapp.chat_application.domain.model.message.MessageType;

@Service
public class MessageDomainService {
    
    // ========== NEW METHODS FOR TESTS ==========
    
    public Message createMessage(String conversationId, String senderId, String recipientId, 
                                 String content, MessageType type, Map<String, Object> metadata) {
        return Message.builder()
                .id(UUID.randomUUID().toString())
                .conversationId(conversationId)
                .senderId(senderId)
                .recipientId(recipientId)
                .content(content)
                .type(type)
                .status(MessageStatus.PENDING)
                .metadata(metadata)
                .createdAt(LocalDateTime.now())
                .edited(false)
                .build();
    }
    
    public void markAsDelivered(Message message) {
        if (message != null && message.getStatus() != MessageStatus.DELIVERED) {
            message.markAsDelivered();
        }
    }
    
    public void markAsRead(Message message) {
        if (message != null && message.getStatus() != MessageStatus.READ) {
            message.markAsRead();
        }
    }
    
    public void updateContent(Message message, String newContent) {
        if (message != null && newContent != null && !newContent.trim().isEmpty()) {
            message.updateContent(newContent);
        }
    }
    
    public boolean canEdit(Message message, String userId) {
        return canEditMessage(message, userId);
    }
    
    // ========== EXISTING METHODS ==========
    
    public boolean canSendMessage(Message message) {
        if (message == null || !message.isValid()) {
            return false;
        }
        
        return message.getContent() == null || message.getContent().length() <= 5000;
    }
    
    public boolean canEditMessage(Message message, String userId) {
        if (message == null || userId == null) {
            return false;
        }
        
        if (!message.isTextMessage()) {
            return false;
        }
        
        if (!message.isSentBy(userId)) {
            return false;
        }
        
        LocalDateTime editDeadline = message.getCreatedAt().plusHours(24);
        return !LocalDateTime.now().isAfter(editDeadline);
    }
    
    public boolean canDeleteMessage(Message message, String userId) {
        if (message == null || userId == null) {
            return false;
        }
        
        return message.isSentBy(userId);
    }
    
    public boolean shouldBatchMessages(List<Message> messages) {
        return messages != null && messages.size() > 10;
    }
    
    public int calculateMessagePriority(Message message) {
        if (message == null) {
            return 0;
        }
        
        if (message.getType() == MessageType.SYSTEM) {
            return 10;
        }
        
        if (message.getType() == MessageType.TEXT) {
            return 5;
        }
        
        if (message.hasAttachment()) {
            return 3;
        }
        
        return 1;
    }
    
    public boolean requiresImmediateDelivery(Message message) {
        if (message == null) {
            return false;
        }
        
        return message.getType() == MessageType.SYSTEM || message.getType() == MessageType.TEXT;
    }
    
    public boolean isValidMessageContent(String content, MessageType type) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        
        return switch (type) {
            case TEXT -> content.length() <= 5000;
            case IMAGE, VIDEO, AUDIO, FILE -> content.startsWith("http://") || content.startsWith("https://");
            case LOCATION -> content.matches("^-?\\d+\\.\\d+,-?\\d+\\.\\d+$");
            default -> true;
        };
    }
    
    public void markMessagesAsDelivered(List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }
        
        for (Message message : messages) {
            if (message.getStatus() == MessageStatus.SENT) {
                message.markAsDelivered();
            }
        }
    }
    
    public void markMessagesAsRead(List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }
        
        for (Message message : messages) {
            if (message.getStatus() != MessageStatus.READ) {
                message.markAsRead();
            }
        }
    }
    
    public List<Message> filterBySender(List<Message> messages, String senderId) {
        if (messages == null || senderId == null) {
            return List.of();
        }
        
        return messages.stream()
                .filter(m -> m.isSentBy(senderId))
                .toList();
    }
    
    public List<Message> filterUnread(List<Message> messages) {
        if (messages == null) {
            return List.of();
        }
        
        return messages.stream()
                .filter(m -> !m.isRead())
                .toList();
    }
    
    public long countUnread(List<Message> messages) {
        if (messages == null) {
            return 0;
        }
        
        return messages.stream()
                .filter(m -> !m.isRead())
                .count();
    }
}