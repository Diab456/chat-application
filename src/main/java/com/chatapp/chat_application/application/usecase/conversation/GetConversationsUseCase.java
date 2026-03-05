package com.chatapp.chat_application.application.usecase.conversation;

import com.chatapp.chat_application.application.dto.response.common.PageResponse;
import com.chatapp.chat_application.application.dto.response.conversation.ConversationResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * GetConversationsUseCase
 * Retrieves all conversations for a user with pagination
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetConversationsUseCase {
    
    private final ConversationRepositoryPort conversationRepository;
    private final UserRepositoryPort userRepository;
    
    @Transactional(readOnly = true)
    public PageResponse<ConversationResponse> execute(String userId, int page, int size) {
        log.info("Fetching conversations for user {}, page: {}, size: {}", userId, page, size);
        
        // 1. Validate input
        validateInput(userId, page, size);
        
        // 2. Fetch conversations for user with pagination
        List<Conversation> conversations = conversationRepository.findByUserId(userId, page, size);
        long totalConversations = conversationRepository.countByUserId(userId);
        
        // 3. Load all participants for conversations
        Map<String, User> userCache = loadParticipants(conversations);
        
        // 4. Map to response DTOs
        List<ConversationResponse> conversationResponses = conversations.stream()
                .map(conversation -> mapToResponse(conversation, userCache, userId))
                .collect(Collectors.toList());
        
        // 5. Calculate pagination info
        int totalPages = (int) Math.ceil((double) totalConversations / size);
        boolean hasNext = page < totalPages - 1;
        boolean hasPrevious = page > 0;
        
        log.info("Retrieved {} conversations for user {}", conversationResponses.size(), userId);
        
        // 6. Return paginated response
        return PageResponse.<ConversationResponse>builder()
                .content(conversationResponses)
                .page(page)
                .size(size)
                .totalElements(totalConversations)
                .totalPages(totalPages)
                .hasNext(hasNext)
                .hasPrevious(hasPrevious)
                .build();
    }
    
    /**
     * Get only active (non-archived) conversations
     */
    @Transactional(readOnly = true)
    public PageResponse<ConversationResponse> executeActiveOnly(String userId, int page, int size) {
        log.info("Fetching active conversations for user {}", userId);
        
        validateInput(userId, page, size);
        
        List<Conversation> conversations = conversationRepository.findActiveByUserId(userId, page, size);
        long totalConversations = conversationRepository.countActiveByUserId(userId);
        
        Map<String, User> userCache = loadParticipants(conversations);
        
        List<ConversationResponse> conversationResponses = conversations.stream()
                .map(conversation -> mapToResponse(conversation, userCache, userId))
                .collect(Collectors.toList());
        
        int totalPages = (int) Math.ceil((double) totalConversations / size);
        
        return PageResponse.<ConversationResponse>builder()
                .content(conversationResponses)
                .page(page)
                .size(size)
                .totalElements(totalConversations)
                .totalPages(totalPages)
                .hasNext(page < totalPages - 1)
                .hasPrevious(page > 0)
                .build();
    }
    
    private void validateInput(String userId, int page, int size) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
        
        if (page < 0) {
            throw new ValidationException("Page number cannot be negative");
        }
        
        if (size < 1 || size > 100) {
            throw new ValidationException("Page size must be between 1 and 100");
        }
    }
    
    private Map<String, User> loadParticipants(List<Conversation> conversations) {
        // Extract unique participant IDs from all conversations
        Set<String> participantIds = new HashSet<>();
        for (Conversation conversation : conversations) {
            if (conversation.getParticipants() != null) {
                participantIds.addAll(conversation.getParticipants());
            }
        }
        
        // Load all users in batch
        List<User> users = userRepository.findByIds(new ArrayList<>(participantIds));
        
        // Create map for quick lookup
        Map<String, User> userMap = new HashMap<>();
        for (User user : users) {
            userMap.put(user.getId(), user);
        }
        
        return userMap;
    }
    
    private ConversationResponse mapToResponse(Conversation conversation, 
                                               Map<String, User> userCache, 
                                               String currentUserId) {
        // Map participants
        List<ConversationResponse.ParticipantInfo> participantInfos = new ArrayList<>();
        if (conversation.getParticipants() != null) {
            for (String participantId : conversation.getParticipants()) {
                User user = userCache.get(participantId);
                if (user != null) {
                    participantInfos.add(ConversationResponse.ParticipantInfo.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .displayName(user.getDisplayName())
                            .avatar(user.getAvatar())
                            .status(user.getStatus().name())
                            .lastSeen(user.getLastSeen())
                            .build());
                }
            }
        }
        
        ConversationResponse.ConversationResponseBuilder builder = ConversationResponse.builder()
                .id(conversation.getId())
                .type(conversation.getType().name())
                .participants(participantInfos)
                .createdBy(conversation.getCreatedBy())
                .unreadCount(conversation.getUnreadCountForUser(currentUserId))
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .archived(conversation.isArchived())
                .muted(conversation.isMuted());
        
        // Add group info if applicable
        if (conversation.isGroupChat()) {
            builder.groupName(conversation.getGroupName())
                   .groupAvatar(conversation.getGroupAvatar())
                   .groupDescription(conversation.getGroupDescription());
        }
        
        // Add last message if present
        if (conversation.getLastMessage() != null) {
            User sender = userCache.get(conversation.getLastMessage().getSenderId());
            builder.lastMessage(ConversationResponse.LastMessageInfo.builder()
                    .content(conversation.getLastMessage().getContent())
                    .senderId(conversation.getLastMessage().getSenderId())
                    .senderName(sender != null ? sender.getDisplayName() : "Unknown")
                    .type(conversation.getLastMessage().getType().name())
                    .timestamp(conversation.getLastMessage().getCreatedAt())
                    .build());
        }
        
        return builder.build();
    }
}