package com.chatapp.chat_application.application.usecase.conversation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.chatapp.chat_application.application.dto.request.conversation.CreateConversationRequest;
import com.chatapp.chat_application.application.dto.response.conversation.ConversationResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.exception.UserNotFoundException;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.ConversationType;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.service.ConversationDomainService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateConversationUseCase {

    private final ConversationRepositoryPort conversationRepository;
    private final UserRepositoryPort userRepository;
    private final ConversationDomainService conversationDomainService;

    public ConversationResponse execute(CreateConversationRequest request) {
        log.info("Creating conversation between users {} and {}",
                request.getUserId1(), request.getUserId2());

        validateRequest(request);

        User user1 = userRepository.findById(request.getUserId1())
                .orElseThrow(() -> UserNotFoundException.byId(request.getUserId1()));

        User user2 = userRepository.findById(request.getUserId2())
                .orElseThrow(() -> UserNotFoundException.byId(request.getUserId2()));

        Optional<Conversation> existingConversation =
                conversationRepository.findByParticipants(request.getUserId1(), request.getUserId2());

        if (existingConversation.isPresent()) {
            log.info("Conversation already exists between users, returning existing conversation");
            return mapToResponse(existingConversation.get(), Arrays.asList(user1, user2));
        }

        Conversation conversation = buildConversation(request.getUserId1(), request.getUserId2());

        if (!conversationDomainService.canCreateConversation(conversation)) {
            throw new ValidationException("Conversation validation failed");
        }

        Conversation savedConversation = conversationRepository.save(conversation);

        log.info("Conversation created successfully with ID: {}", savedConversation.getId());

        return mapToResponse(savedConversation, Arrays.asList(user1, user2));
    }

    private void validateRequest(CreateConversationRequest request) {
        if (request == null) {
            throw new ValidationException("Create conversation request cannot be null");
        }
        if (request.getUserId1() == null || request.getUserId1().trim().isEmpty()) {
            throw new ValidationException("User ID 1 is required");
        }
        if (request.getUserId2() == null || request.getUserId2().trim().isEmpty()) {
            throw new ValidationException("User ID 2 is required");
        }
        if (request.getUserId1().equals(request.getUserId2())) {
            throw new ValidationException("Cannot create conversation with yourself");
        }
    }

    private Conversation buildConversation(String userId1, String userId2) {
        List<String> participants = new ArrayList<>();
        participants.add(userId1);
        participants.add(userId2);

        Map<String, Integer> unreadCount = new HashMap<>();
        unreadCount.put(userId1, 0);
        unreadCount.put(userId2, 0);

        return Conversation.builder()
                .type(ConversationType.PRIVATE)
                .participants(participants)
                .unreadCount(unreadCount)
                .createdBy(userId1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .archived(false)
                .muted(false)
                .build();
    }

    private ConversationResponse mapToResponse(Conversation conversation, List<User> users) {
        List<ConversationResponse.ParticipantInfo> participantInfos = new ArrayList<>();
        for (User user : users) {
            participantInfos.add(ConversationResponse.ParticipantInfo.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .displayName(user.getDisplayName())
                    .avatar(user.getAvatar())
                    .status(user.getStatus().name())
                    .build());
        }

        ConversationResponse.ConversationResponseBuilder builder = ConversationResponse.builder()
                .id(conversation.getId())
                .type(conversation.getType().name())
                .participants(participantInfos)
                .createdBy(conversation.getCreatedBy())
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .archived(conversation.isArchived())
                .muted(conversation.isMuted());

        if (conversation.getLastMessage() != null) {
            builder.lastMessage(ConversationResponse.LastMessageInfo.builder()
                    .content(conversation.getLastMessage().getContent())
                    .senderId(conversation.getLastMessage().getSenderId())
                    .timestamp(conversation.getLastMessage().getCreatedAt())
                    .build());
        }

        return builder.build();
    }
}