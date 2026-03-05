package com.chatapp.chat_application.application.usecase.conversation;

import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.domain.exception.ConversationNotFoundException;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.service.ConversationDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * DeleteConversationUseCase
 * Handles conversation deletion with authorization and cleanup
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteConversationUseCase {
    
    private final ConversationRepositoryPort conversationRepository;
    private final MessageRepositoryPort messageRepository;
    private final MessageQueuePort messageQueue;
    private final ConversationDomainService conversationDomainService;
    
    @Transactional
    public void execute(String conversationId, String userId) {
        log.info("Deleting conversation {} by user {}", conversationId, userId);
        
        // 1. Validate input
        validateInput(conversationId, userId);
        
        // 2. Find conversation
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        // 3. Verify user can delete
        if (!conversationDomainService.canDeleteConversation(conversation, userId)) {
            throw new ValidationException(
                "Only conversation creator can delete group chats. Private chats can be deleted by participants."
            );
        }
        
        // 4. Delete all messages in conversation
        deleteConversationMessages(conversationId);
        
        // 5. Delete conversation
        conversationRepository.delete(conversationId);
        
        // 6. Notify other participants
        notifyConversationDeletion(conversation, userId);
        
        log.info("Conversation {} deleted successfully", conversationId);
    }
    
    /**
     * Archive conversation instead of deleting (soft delete)
     */
    @Transactional
    public void executeArchive(String conversationId, String userId) {
        log.info("Archiving conversation {} by user {}", conversationId, userId);
        
        // 1. Validate input
        validateInput(conversationId, userId);
        
        // 2. Find conversation
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        // 3. Verify user can archive
        if (!conversationDomainService.canArchiveConversation(conversation, userId)) {
            throw new ValidationException("User cannot archive this conversation");
        }
        
        // 4. Archive conversation
        conversation.archive();
        
        // 5. Save changes
        conversationRepository.save(conversation);
        
        log.info("Conversation {} archived successfully", conversationId);
    }
    
    /**
     * Unarchive conversation
     */
    @Transactional
    public void executeUnarchive(String conversationId, String userId) {
        log.info("Unarchiving conversation {} by user {}", conversationId, userId);
        
        // 1. Validate input
        validateInput(conversationId, userId);
        
        // 2. Find conversation
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        // 3. Verify user is participant
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User is not a participant in this conversation");
        }
        
        // 4. Unarchive conversation
        conversation.unarchive();
        
        // 5. Save changes
        conversationRepository.save(conversation);
        
        log.info("Conversation {} unarchived successfully", conversationId);
    }
    
    /**
     * Leave conversation (for group chats)
     */
    @Transactional
    public void executeLeave(String conversationId, String userId) {
        log.info("User {} leaving conversation {}", userId, conversationId);
        
        // 1. Validate input
        validateInput(conversationId, userId);
        
        // 2. Find conversation
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        // 3. Verify it's a group chat
        if (!conversation.isGroupChat()) {
            throw new ValidationException("Cannot leave a private conversation. Use delete instead.");
        }
        
        // 4. Verify user is participant
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User is not a participant in this conversation");
        }
        
        // 5. Remove user from conversation
        conversation.removeParticipant(userId);
        
        // 6. If no participants left, delete conversation
        if (conversation.getParticipantCount() == 0) {
            deleteConversationMessages(conversationId);
            conversationRepository.delete(conversationId);
            log.info("Conversation {} deleted (no participants remaining)", conversationId);
            return;
        }
        
        // 7. Save changes
        conversationRepository.save(conversation);
        
        // 8. Notify remaining participants
        notifyUserLeft(conversation, userId);
        
        log.info("User {} left conversation {} successfully", userId, conversationId);
    }
    
    private void validateInput(String conversationId, String userId) {
        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
    }
    
    private void deleteConversationMessages(String conversationId) {
        log.debug("Deleting all messages in conversation {}", conversationId);
        
        // Delete all messages in the conversation
        long deletedCount = messageRepository.deleteByConversationId(conversationId);
        
        log.debug("Deleted {} messages from conversation {}", deletedCount, conversationId);
    }
    
    private void notifyConversationDeletion(Conversation conversation, String deletedBy) {
        // Create notification payload
        var deletionNotification = new java.util.HashMap<String, Object>();
        deletionNotification.put("conversationId", conversation.getId());
        deletionNotification.put("action", "deleted");
        deletionNotification.put("deletedBy", deletedBy);
        deletionNotification.put("timestamp", java.time.LocalDateTime.now());
        
        // Notify all participants except the one who deleted
        for (String participantId : conversation.getParticipants()) {
            if (!participantId.equals(deletedBy)) {
                messageQueue.sendToUser(participantId, deletionNotification);
            }
        }
        
        log.debug("Notified participants about conversation deletion");
    }
    
    private void notifyUserLeft(Conversation conversation, String userId) {
        // Create notification payload
        var leaveNotification = new java.util.HashMap<String, Object>();
        leaveNotification.put("conversationId", conversation.getId());
        leaveNotification.put("action", "user_left");
        leaveNotification.put("userId", userId);
        leaveNotification.put("timestamp", java.time.LocalDateTime.now());
        leaveNotification.put("remainingParticipants", conversation.getParticipantCount());
        
        // Notify all remaining participants
        for (String participantId : conversation.getParticipants()) {
            messageQueue.sendToUser(participantId, leaveNotification);
        }
        
        log.debug("Notified participants that user {} left conversation", userId);
    }
}