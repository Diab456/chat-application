package com.chatapp.chat_application.shared.validation.validators;

import com.chatapp.chat_application.application.exception.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class MessageValidator {
    
    private static final int MAX_MESSAGE_LENGTH = 10000;
    private static final int MIN_MESSAGE_LENGTH = 1;
    
    public void validateMessageContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new ValidationException("Message content cannot be empty");
        }
        
        if (content.length() < MIN_MESSAGE_LENGTH) {
            throw new ValidationException("Message content is too short");
        }
        
        if (content.length() > MAX_MESSAGE_LENGTH) {
            throw new ValidationException("Message content exceeds maximum length of " + MAX_MESSAGE_LENGTH + " characters");
        }
    }
    
    public void validateMessageId(String messageId) {
        if (messageId == null || messageId.trim().isEmpty()) {
            throw new ValidationException("Message ID is required");
        }
    }
    
    public void validateConversationId(String conversationId) {
        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
    }
    
    public void validateSenderId(String senderId) {
        if (senderId == null || senderId.trim().isEmpty()) {
            throw new ValidationException("Sender ID is required");
        }
    }
    
    public void validateUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
    }
    
    public boolean isValidMessageContent(String content) {
        return content != null && 
               !content.trim().isEmpty() && 
               content.length() >= MIN_MESSAGE_LENGTH && 
               content.length() <= MAX_MESSAGE_LENGTH;
    }
}