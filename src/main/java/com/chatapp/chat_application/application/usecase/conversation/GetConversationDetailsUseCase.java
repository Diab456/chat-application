package com.chatapp.chat_application.application.usecase.conversation;

import com.chatapp.chat_application.application.dto.response.conversation.ConversationResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.GroupChatRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.exception.ConversationNotFoundException;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.GroupChat;
import com.chatapp.chat_application.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * GetConversationDetailsUseCase
 * Retrieves detailed information about a specific conversation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetConversationDetailsUseCase {
    
    private final ConversationRepositoryPort conversationRepository;
    private final GroupChatRepositoryPort groupChatRepository;
    private final UserRepositoryPort userRepository;
    
    @Transactional(readOnly = true)
    public ConversationResponse execute(String conversationId, String userId) {
        log.info("Fetching conversation details for conversation {} by user {}", conversationId, userId);
        
        // 1. Validate input
        validateInput(conversationId, userId);
        
        // 2. Find conversation
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        // 3. Verify user is participant
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User is not a participant in this conversation");
        }
        
        // 4. Load participant details
        Map<String, User> participants = loadParticipantDetails(conversation.getParticipants());
        
        // 5. Load group details if applicable
        GroupChat groupChat = null;
        if (conversation.isGroupChat()) {
            groupChat = groupChatRepository.findByConversationId(conversationId).orElse(null);
        }
        
        log.info("Conversation details loaded successfully for {}", conversationId);
        
        // 6. Map to detailed response
        return mapToDetailedResponse(conversation, participants, groupChat, userId);
    }
    
    private void validateInput(String conversationId, String userId) {
        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
    }
    
    private Map<String, User> loadParticipantDetails(List<String> participantIds) {
        if (participantIds == null || participantIds.isEmpty()) {
            return Collections.emptyMap();
        }
        
        List<User> users = userRepository.findByIds(participantIds);
        
        Map<String, User> userMap = new HashMap<>();
        for (User user : users) {
            userMap.put(user.getId(), user);
        }
        
        return userMap;
    }
    
    private ConversationResponse mapToDetailedResponse(Conversation conversation,
                                                       Map<String, User> userMap,
                                                       GroupChat groupChat,
                                                       String currentUserId) {
        // Map participants with full details
        List<ConversationResponse.ParticipantInfo> participantInfos = new ArrayList<>();
        for (String participantId : conversation.getParticipants()) {
            User user = userMap.get(participantId);
            if (user != null) {
                ConversationResponse.ParticipantInfo.ParticipantInfoBuilder participantBuilder = 
                        ConversationResponse.ParticipantInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .displayName(user.getDisplayName())
                        .avatar(user.getAvatar())
                        .status(user.getStatus().name())
                        .lastSeen(user.getLastSeen());
                
                // Add group-specific info if available
                if (groupChat != null) {
                    participantBuilder.isAdmin(groupChat.isAdmin(participantId))
                                    .isCreator(groupChat.isCreator(participantId))
                                    .joinedAt(groupChat.getMemberJoinedAt(participantId));
                }
                
                participantInfos.add(participantBuilder.build());
            }
        }
        
        ConversationResponse.ConversationResponseBuilder builder = ConversationResponse.builder()
                .id(conversation.getId())
                .type(conversation.getType().name())
                .participants(participantInfos)
                .participantCount(conversation.getParticipantCount())
                .createdBy(conversation.getCreatedBy())
                .unreadCount(conversation.getUnreadCountForUser(currentUserId))
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .archived(conversation.isArchived())
                .muted(conversation.isMuted());
        
        // Add group-specific details
        if (conversation.isGroupChat() && groupChat != null) {
            builder.groupName(groupChat.getName())
                   .groupAvatar(groupChat.getAvatar())
                   .groupDescription(groupChat.getDescription())
                   .adminIds(groupChat.getAdminIds())
                   .maxMembers(groupChat.getMaxMembers())
                   .allowMemberAddOthers(groupChat.isAllowMemberAddOthers())
                   .allowMemberEditInfo(groupChat.isAllowMemberEditInfo());
        }
        
        // Add last message details
        if (conversation.getLastMessage() != null) {
            User sender = userMap.get(conversation.getLastMessage().getSenderId());
            builder.lastMessage(ConversationResponse.LastMessageInfo.builder()
                    .id(conversation.getLastMessage().getId())
                    .content(conversation.getLastMessage().getContent())
                    .senderId(conversation.getLastMessage().getSenderId())
                    .senderName(sender != null ? sender.getDisplayName() : "Unknown")
                    .senderAvatar(sender != null ? sender.getAvatar() : null)
                    .type(conversation.getLastMessage().getType().name())
                    .status(conversation.getLastMessage().getStatus().name())
                    .timestamp(conversation.getLastMessage().getCreatedAt())
                    .build());
        }
        
        return builder.build();
    }
}