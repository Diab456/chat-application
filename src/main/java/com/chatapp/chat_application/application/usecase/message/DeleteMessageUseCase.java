package com.chatapp.chat_application.application.usecase.message;

import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.domain.exception.InvalidMessageException;
import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.service.MessageDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * DeleteMessageUseCase
 * Handles message deletion with authorization
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteMessageUseCase {
    
    private final MessageRepositoryPort messageRepository;
    private final MessageQueuePort messageQueue;
    private final MessageDomainService messageDomainService;
    
    @Transactional
    public void execute(String messageId, String userId) {
        log.info("Deleting message {} by user {}", messageId, userId);
        
        // 1. Validate input
        validateInput(messageId, userId);
        
        // 2. Find message
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> InvalidMessageException.missingConversation());
        
        // 3. Verify user can delete (sender only)
        if (!messageDomainService.canDeleteMessage(message, userId)) {
            throw new ValidationException("Only the message sender can delete this message");
        }
        
        // 4. Delete message (soft delete - mark as deleted)
        softDeleteMessage(message);
        
        // 5. Save to repository
        messageRepository.save(message);
        
        // 6. Notify conversation participants
        notifyMessageDeletion(message);
        
        log.info("Message {} deleted successfully", messageId);
    }
    
    /**
     * Hard delete - permanently removes message from database
     */
    @Transactional
    public void executeHardDelete(String messageId, String userId) {
        log.info("Hard deleting message {} by user {}", messageId, userId);
        
        // 1. Validate input
        validateInput(messageId, userId);
        
        // 2. Find message
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> InvalidMessageException.missingConversation());
        
        // 3. Verify user can delete
        if (!messageDomainService.canDeleteMessage(message, userId)) {
            throw new ValidationException("Only the message sender can delete this message");
        }
        
        // 4. Hard delete from repository
        messageRepository.delete(messageId);
        
        // 5. Notify conversation participants
        notifyMessageDeletion(message);
        
        log.info("Message {} hard deleted successfully", messageId);
    }
    
    private void validateInput(String messageId, String userId) {
        if (messageId == null || messageId.trim().isEmpty()) {
            throw new ValidationException("Message ID is required");
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
    }
    
    private void softDeleteMessage(Message message) {
        // Mark message as deleted by clearing content and adding metadata
        message.setContent("[Message deleted]");
        
        if (message.getMetadata() == null) {
            message.setMetadata(new java.util.HashMap<>());
        }
        message.getMetadata().put("deleted", true);
        message.getMetadata().put("deletedAt", java.time.LocalDateTime.now().toString());
    }
    
    private void notifyMessageDeletion(Message message) {
        // Create notification payload
        var deletionNotification = new java.util.HashMap<String, Object>();
        deletionNotification.put("messageId", message.getId());
        deletionNotification.put("conversationId", message.getConversationId());
        deletionNotification.put("action", "deleted");
        
        // Send to all conversation participants via WebSocket
        messageQueue.notifyMessageDeletion(message.getConversationId(), deletionNotification);
    }
}