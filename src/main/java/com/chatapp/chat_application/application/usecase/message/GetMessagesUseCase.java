package com.chatapp.chat_application.application.usecase.message;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatapp.chat_application.application.dto.response.common.PageResponse;
import com.chatapp.chat_application.application.dto.response.message.MessageResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.exception.ConversationNotFoundException;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.model.user.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * GetMessagesUseCase
 * Retrieves paginated messages for a conversation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetMessagesUseCase {
    
    private final MessageRepositoryPort messageRepository;
    private final ConversationRepositoryPort conversationRepository;
    private final UserRepositoryPort userRepository;
    
    @Transactional(readOnly = true)
    public PageResponse<MessageResponse> execute(String conversationId, String userId, int page, int size) {
        log.info("Fetching messages for conversation {} by user {}, page: {}, size: {}", 
                conversationId, userId, page, size);
        
        validateInput(conversationId, userId, page, size);
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User is not a participant in this conversation");
        }
        
        List<Message> messages = messageRepository.findByConversationId(conversationId, page, size);
        long totalMessages = messageRepository.countByConversationId(conversationId);
        
        Map<String, User> userCache = loadSenders(messages);
        
        List<MessageResponse> messageResponses = messages.stream()
                .map(message -> mapToResponse(message, userCache.get(message.getSenderId())))
                .collect(Collectors.toList());
        
        int totalPages = (int) Math.ceil((double) totalMessages / size);
        boolean hasNext = page < totalPages - 1;
        boolean hasPrevious = page > 0;
        
        log.info("Retrieved {} messages for conversation {}", messageResponses.size(), conversationId);
        
        return PageResponse.<MessageResponse>builder()
                .content(messageResponses)
                .page(page)
                .size(size)
                .totalElements(totalMessages)
                .totalPages(totalPages)
                .hasNext(hasNext)
                .hasPrevious(hasPrevious)
                .build();
    }
    
    private void validateInput(String conversationId, String userId, int page, int size) {
        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
        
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
    
    private Map<String, User> loadSenders(List<Message> messages) {
        List<String> senderIds = messages.stream()
                .map(Message::getSenderId)
                .distinct()
                .collect(Collectors.toList());
        
        List<User> users = userRepository.findByIds(senderIds);
        
        Map<String, User> userMap = new HashMap<>();
        for (User user : users) {
            userMap.put(user.getId(), user);
        }
        
        return userMap;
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