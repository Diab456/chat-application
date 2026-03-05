package com.chatapp.chat_application.application.usecase.message;

import com.chatapp.chat_application.application.dto.request.message.EditMessageRequest;
import com.chatapp.chat_application.application.dto.response.message.MessageResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.exception.InvalidMessageException;
import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.service.MessageDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * EditMessageUseCase
 * Handles message editing with validation and time restrictions
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EditMessageUseCase {
    
    private final MessageRepositoryPort messageRepository;
    private final UserRepositoryPort userRepository;
    private final MessageQueuePort messageQueue;
    private final MessageDomainService messageDomainService;
    
    @Transactional
    public MessageResponse execute(EditMessageRequest request) {
        log.info("Editing message {} by user {}", request.getMessageId(), request.getUserId());
        
        // 1. Validate request
        validateRequest(request);
        
        // 2. Find message
        Message message = messageRepository.findById(request.getMessageId())
                .orElseThrow(() -> InvalidMessageException.missingConversation());
        
        // 3. Verify user can edit (sender only, text messages only, within 24h)
        if (!messageDomainService.canEditMessage(message, request.getUserId())) {
            throw InvalidMessageException.cannotEditMessage(
                "Only text messages can be edited by the sender within 24 hours"
            );
        }
        
        // 4. Validate new content
        if (request.getNewContent() == null || request.getNewContent().trim().isEmpty()) {
            throw InvalidMessageException.emptyContent();
        }
        
        if (!messageDomainService.isValidMessageContent(
                request.getNewContent(), message.getType())) {
            throw InvalidMessageException.contentTooLong(5000);
        }
        
        // 5. Update message content
        message.updateContent(request.getNewContent());
        
        // 6. Save to repository
        Message updatedMessage = messageRepository.save(message);
        
        // 7. Notify conversation participants
        notifyMessageEdit(updatedMessage);
        
        log.info("Message {} edited successfully", request.getMessageId());
        
        // 8. Return updated message response
        User sender = userRepository.findById(message.getSenderId()).orElse(null);
        return mapToResponse(updatedMessage, sender);
    }
    
    private void validateRequest(EditMessageRequest request) {
        if (request == null) {
            throw new ValidationException("Edit request cannot be null");
        }
        
        if (request.getMessageId() == null || request.getMessageId().trim().isEmpty()) {
            throw new ValidationException("Message ID is required");
        }
        
        if (request.getUserId() == null || request.getUserId().trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
        
        if (request.getNewContent() == null || request.getNewContent().trim().isEmpty()) {
            throw new ValidationException("New content is required");
        }
        
        if (request.getNewContent().length() > 5000) {
            throw InvalidMessageException.contentTooLong(5000);
        }
    }
    
    private void notifyMessageEdit(Message message) {
        // Create notification payload
        var editNotification = new java.util.HashMap<String, Object>();
        editNotification.put("messageId", message.getId());
        editNotification.put("conversationId", message.getConversationId());
        editNotification.put("content", message.getContent());
        editNotification.put("edited", true);
        editNotification.put("editedAt", message.getEditedAt());
        editNotification.put("action", "edited");
        
        // Send to all conversation participants via WebSocket
        messageQueue.notifyMessageUpdate(message.getConversationId(), editNotification);
    }
    
    private MessageResponse mapToResponse(Message message, User sender) {
        MessageResponse.MessageResponseBuilder builder = MessageResponse.builder()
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
                .editedAt(message.getEditedAt());
        
        if (sender != null) {
            builder.senderName(sender.getDisplayName())
                   .senderAvatar(sender.getAvatar());
        }
        
        return builder.build();
    }
}