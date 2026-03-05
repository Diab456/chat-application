package com.chatapp.chat_application.application.usecase.presence;

import com.chatapp.chat_application.application.dto.request.presence.TypingIndicatorRequest;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.CacheServicePort;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.domain.event.UserTypingEvent;
import com.chatapp.chat_application.domain.exception.ConversationNotFoundException;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * TrackTypingIndicatorUseCase
 * Manages and broadcasts typing indicators in conversations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrackTypingIndicatorUseCase {
    
    private final ConversationRepositoryPort conversationRepository;
    private final CacheServicePort cacheService;
    private final MessageQueuePort messageQueue;
    
    private static final long TYPING_TTL_SECONDS = 5L; // 5 seconds
    private static final String TYPING_KEY_PREFIX = "typing:";
    
    @Transactional(readOnly = true)
    public void execute(TypingIndicatorRequest request) {
        log.debug("Tracking typing indicator for user {} in conversation {}", 
                request.getUserId(), request.getConversationId());
        
        // 1. Validate request
        validateRequest(request);
        
        // 2. Verify conversation exists
        Conversation conversation = conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> ConversationNotFoundException.byId(request.getConversationId()));
        
        // 3. Verify user is participant
        if (!conversation.hasParticipant(request.getUserId())) {
            throw new ValidationException("User is not a participant in this conversation");
        }
        
        // 4. Store typing status in cache
        storeTypingStatus(request.getUserId(), request.getConversationId(), request.isTyping());
        
        // 5. Publish typing event
        publishTypingEvent(request.getUserId(), request.getConversationId(), request.isTyping());
        
        // 6. Notify other participants via WebSocket
        notifyParticipants(conversation, request.getUserId(), request.isTyping());
        
        log.debug("Typing indicator updated successfully");
    }
    
    /**
     * Start typing
     */
    @Transactional(readOnly = true)
    public void executeStartTyping(String userId, String conversationId) {
        log.debug("User {} started typing in conversation {}", userId, conversationId);
        
        validateUserAndConversation(userId, conversationId);
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User is not a participant in this conversation");
        }
        
        storeTypingStatus(userId, conversationId, true);
        publishTypingEvent(userId, conversationId, true);
        notifyParticipants(conversation, userId, true);
    }
    
    /**
     * Stop typing
     */
    @Transactional(readOnly = true)
    public void executeStopTyping(String userId, String conversationId) {
        log.debug("User {} stopped typing in conversation {}", userId, conversationId);
        
        validateUserAndConversation(userId, conversationId);
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User is not a participant in this conversation");
        }
        
        // Remove from cache
        removeTypingStatus(userId, conversationId);
        
        publishTypingEvent(userId, conversationId, false);
        notifyParticipants(conversation, userId, false);
    }
    
    /**
     * Get who is currently typing in a conversation
     */
    @Transactional(readOnly = true)
    public Map<String, Boolean> executeGetTypingUsers(String conversationId) {
        log.debug("Getting typing users for conversation {}", conversationId);
        
        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        Map<String, Boolean> typingUsers = new HashMap<>();
        
        // Check each participant's typing status
        for (String participantId : conversation.getParticipants()) {
            Boolean isTyping = getTypingStatus(participantId, conversationId);
            if (isTyping != null && isTyping) {
                typingUsers.put(participantId, true);
            }
        }
        
        return typingUsers;
    }
    
    /**
     * Clear all typing indicators for a user (when they disconnect)
     */
    public void executeClearUserTyping(String userId) {
        log.debug("Clearing all typing indicators for user {}", userId);
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
        
        // Get user's conversations
        var conversations = conversationRepository.findByUserId(userId, 0, 100);
        
        for (Conversation conversation : conversations) {
            Boolean wasTyping = getTypingStatus(userId, conversation.getId());
            if (wasTyping != null && wasTyping) {
                removeTypingStatus(userId, conversation.getId());
                publishTypingEvent(userId, conversation.getId(), false);
                notifyParticipants(conversation, userId, false);
            }
        }
    }
    
    private void validateRequest(TypingIndicatorRequest request) {
        if (request == null) {
            throw new ValidationException("Typing indicator request cannot be null");
        }
        
        validateUserAndConversation(request.getUserId(), request.getConversationId());
    }
    
    private void validateUserAndConversation(String userId, String conversationId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
        
        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
    }
    
    private void storeTypingStatus(String userId, String conversationId, boolean isTyping) {
        String cacheKey = buildTypingKey(userId, conversationId);
        
        if (isTyping) {
            // Store with TTL - will auto-expire after 5 seconds
            cacheService.set(cacheKey, true, TYPING_TTL_SECONDS);
        } else {
            // Remove immediately
            cacheService.delete(cacheKey);
        }
    }
    
    private void removeTypingStatus(String userId, String conversationId) {
        String cacheKey = buildTypingKey(userId, conversationId);
        cacheService.delete(cacheKey);
    }
    
    private Boolean getTypingStatus(String userId, String conversationId) {
        String cacheKey = buildTypingKey(userId, conversationId);
        return cacheService.get(cacheKey, Boolean.class);
    }
    
    private String buildTypingKey(String userId, String conversationId) {
        return TYPING_KEY_PREFIX + conversationId + ":" + userId;
    }
    
    private void publishTypingEvent(String userId, String conversationId, boolean isTyping) {
        UserTypingEvent event = UserTypingEvent.create(userId, conversationId, isTyping);
        messageQueue.publishTypingEvent(event);
    }
    
    private void notifyParticipants(Conversation conversation, String typingUserId, boolean isTyping) {
        // Create notification payload
        var notification = new HashMap<String, Object>();
        notification.put("action", isTyping ? "user_typing" : "user_stopped_typing");
        notification.put("conversationId", conversation.getId());
        notification.put("userId", typingUserId);
        notification.put("isTyping", isTyping);
        notification.put("timestamp", LocalDateTime.now());
        
        // Send to all participants except the typing user
        for (String participantId : conversation.getParticipants()) {
            if (!participantId.equals(typingUserId)) {
                messageQueue.sendToUser(participantId, notification);
            }
        }
        
        log.trace("Notified {} participants about typing status for user {}", 
                conversation.getParticipants().size() - 1, typingUserId);
    }
}