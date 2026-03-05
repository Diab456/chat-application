package com.chatapp.chat_application.application.usecase.message;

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
import com.chatapp.chat_application.shared.mapper.MessageMapper;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetMessagesWithPaginationUseCase {
    
    private final MessageRepositoryPort messageRepository;
    private final ConversationRepositoryPort conversationRepository;
    private final UserRepositoryPort userRepository;
    private final MessageMapper messageMapper;
    
    private static final int MAX_PAGE_SIZE = 100;
    
    @Transactional(readOnly = true)
    @Timed(value = "message.get.paginated", description = "Time to get paginated messages")
    public PageResponse<MessageResponse> execute(String conversationId, String userId, int page, int size) {
        log.debug("Getting messages for conversation: {}, page: {}, size: {}", conversationId, page, size);
        
        // Validate inputs
        validateInputs(conversationId, userId, page, size);
        
        // Verify conversation exists and user is participant
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User is not a participant in this conversation");
        }
        
        // Adjust size if needed
        size = Math.min(size, MAX_PAGE_SIZE);
        
        // Get messages with pagination
        List<Message> messages = messageRepository.findByConversationId(conversationId, page, size);
        
        // Get total count
        long totalElements = messageRepository.countByConversationId(conversationId);
        
        // Batch load senders to prevent N+1 query
        List<String> senderIds = messages.stream()
                .map(Message::getSenderId)
                .distinct()
                .collect(Collectors.toList());
        
        List<User> senders = userRepository.findByIds(senderIds);
        Map<String, User> senderMap = senders.stream()
                .collect(Collectors.toMap(User::getId, user -> user));
        
        // Map to responses
        List<MessageResponse> messageResponses = messages.stream()
                .map(message -> {
                    MessageResponse response = messageMapper.toResponse(message);
                    User sender = senderMap.get(message.getSenderId());
                    if (sender != null) {
                        // Set sender info if MessageResponse has these fields
                        // Otherwise, the mapper should handle this
                    }
                    return response;
                })
                .collect(Collectors.toList());
        
        // Calculate pagination metadata
        int totalPages = (int) Math.ceil((double) totalElements / size);
        boolean hasNext = (page + 1) < totalPages;
        boolean hasPrevious = page > 0;
        
        return PageResponse.<MessageResponse>builder()
                .content(messageResponses)
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .hasNext(hasNext)
                .hasPrevious(hasPrevious)
                .build();
    }
    
    private void validateInputs(String conversationId, String userId, int page, int size) {
        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
        
        if (page < 0) {
            throw new ValidationException("Page number must be non-negative");
        }
        
        if (size <= 0) {
            throw new ValidationException("Page size must be positive");
        }
        
        if (size > MAX_PAGE_SIZE) {
            log.warn("Requested page size {} exceeds maximum {}, using maximum", size, MAX_PAGE_SIZE);
        }
    }
}