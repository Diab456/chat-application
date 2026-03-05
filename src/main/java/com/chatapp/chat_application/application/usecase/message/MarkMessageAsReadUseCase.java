package com.chatapp.chat_application.application.usecase.message;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.domain.event.MessageReadEvent;
import com.chatapp.chat_application.domain.exception.InvalidMessageException;
import com.chatapp.chat_application.domain.model.message.Message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * MarkMessageAsReadUseCase
 * Marks messages as read and sends read receipts
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MarkMessageAsReadUseCase {
    
    private final MessageRepositoryPort messageRepository;
    private final MessageQueuePort messageQueue;
    
    @Transactional
    public void execute(String messageId, String userId) {
        log.info("Marking message {} as read by user {}", messageId, userId);
        
        validateInput(messageId, userId);
        
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> InvalidMessageException.missingConversation());
        
        if (!canMarkAsRead(message, userId)) {
            throw new ValidationException("User cannot mark this message as read");
        }
        
        if (message.isRead()) {
            log.debug("Message {} already marked as read", messageId);
            return;
        }
        
        message.markAsRead();
        
        messageRepository.save(message);
        
        publishReadReceiptEvent(message);
        
        log.info("Message {} marked as read successfully", messageId);
    }
    
    @Transactional
    public void executeBatch(String conversationId, String userId) {
        log.info("Marking all messages in conversation {} as read by user {}", conversationId, userId);
        
        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
        
        var unreadMessages = messageRepository.findUnreadByConversationAndRecipient(conversationId, userId);
        
        if (unreadMessages.isEmpty()) {
            log.debug("No unread messages found in conversation {}", conversationId);
            return;
        }
        
        for (Message message : unreadMessages) {
            message.markAsRead();
            publishReadReceiptEvent(message);
        }
        
        messageRepository.saveAll(unreadMessages);
        
        log.info("Marked {} messages as read in conversation {}", unreadMessages.size(), conversationId);
    }
    
    private void validateInput(String messageId, String userId) {
        if (messageId == null || messageId.trim().isEmpty()) {
            throw new ValidationException("Message ID is required");
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
    }
    
    private boolean canMarkAsRead(Message message, String userId) {
        if (message.getRecipientId() != null) {
            return message.getRecipientId().equals(userId);
        }
        
        return !message.getSenderId().equals(userId);
    }
    
    private void publishReadReceiptEvent(Message message) {
        MessageReadEvent event = MessageReadEvent.create(
                message.getId(),
                message.getConversationId(),
                message.getSenderId(),
                message.getRecipientId()
        );
        
        messageQueue.publishMessageReadEvent(event);
        
        messageQueue.sendReadReceiptToUser(message.getSenderId(), message.getId());
    }
}