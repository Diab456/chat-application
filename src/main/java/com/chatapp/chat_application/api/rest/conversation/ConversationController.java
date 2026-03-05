package com.chatapp.chat_application.api.rest.conversation;

import com.chatapp.chat_application.application.dto.request.conversation.CreateConversationRequest;
import com.chatapp.chat_application.application.dto.response.common.ApiResponse;
import com.chatapp.chat_application.application.dto.response.common.PageResponse;
import com.chatapp.chat_application.application.dto.response.conversation.ConversationResponse;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.application.usecase.conversation.CreateConversationUseCase;
import com.chatapp.chat_application.application.usecase.conversation.GetConversationsUseCase;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class ConversationController {
    
    private final CreateConversationUseCase createConversationUseCase;
    private final GetConversationsUseCase getConversationsUseCase;
    private final ConversationRepositoryPort conversationRepository;
    private final UserRepositoryPort userRepository;
    
    @PostMapping
    public ResponseEntity<ApiResponse<ConversationResponse>> createConversation(
            @RequestBody CreateConversationRequest request) {
        
        ConversationResponse response = createConversationUseCase.execute(request);
        
        return ResponseEntity.ok(ApiResponse.success("Conversation created successfully", response));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ConversationResponse>>> getConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        PageResponse<ConversationResponse> response = getConversationsUseCase.execute(currentUserId, page, size);
        
        return ResponseEntity.ok(ApiResponse.success("Conversations retrieved successfully", response));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConversationResponse>> getConversationById(@PathVariable String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!conversation.hasParticipant(currentUserId)) {
            throw new RuntimeException("Access denied");
        }
        
        ConversationResponse response = mapToResponse(conversation, currentUserId);
        
        return ResponseEntity.ok(ApiResponse.success("Conversation retrieved successfully", response));
    }
    
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<PageResponse<ConversationResponse>>> getActiveConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        List<Conversation> conversations = conversationRepository.findActiveByUserId(currentUserId, page, size);
        long totalElements = conversationRepository.countActiveByUserId(currentUserId);
        
        List<ConversationResponse> responses = conversations.stream()
                .map(conv -> mapToResponse(conv, currentUserId))
                .collect(Collectors.toList());
        
        int totalPages = (int) Math.ceil((double) totalElements / size);
        boolean hasNext = page < totalPages - 1;
        boolean hasPrevious = page > 0;
        
        PageResponse<ConversationResponse> response = PageResponse.<ConversationResponse>builder()
                .content(responses)
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .hasNext(hasNext)
                .hasPrevious(hasPrevious)
                .build();
        
        return ResponseEntity.ok(ApiResponse.success("Active conversations retrieved successfully", response));
    }
    
    @PutMapping("/{id}/archive")
    public ResponseEntity<ApiResponse<ConversationResponse>> archiveConversation(@PathVariable String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!conversation.hasParticipant(currentUserId)) {
            throw new RuntimeException("Access denied");
        }
        
        conversation.archive();
        conversationRepository.save(conversation);
        
        ConversationResponse response = mapToResponse(conversation, currentUserId);
        
        return ResponseEntity.ok(ApiResponse.success("Conversation archived successfully", response));
    }
    
    @PutMapping("/{id}/unarchive")
    public ResponseEntity<ApiResponse<ConversationResponse>> unarchiveConversation(@PathVariable String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!conversation.hasParticipant(currentUserId)) {
            throw new RuntimeException("Access denied");
        }
        
        conversation.unarchive();
        conversationRepository.save(conversation);
        
        ConversationResponse response = mapToResponse(conversation, currentUserId);
        
        return ResponseEntity.ok(ApiResponse.success("Conversation unarchived successfully", response));
    }
    
    @PutMapping("/{id}/mute")
    public ResponseEntity<ApiResponse<ConversationResponse>> muteConversation(@PathVariable String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!conversation.hasParticipant(currentUserId)) {
            throw new RuntimeException("Access denied");
        }
        
        conversation.mute();
        conversationRepository.save(conversation);
        
        ConversationResponse response = mapToResponse(conversation, currentUserId);
        
        return ResponseEntity.ok(ApiResponse.success("Conversation muted successfully", response));
    }
    
    @PutMapping("/{id}/unmute")
    public ResponseEntity<ApiResponse<ConversationResponse>> unmuteConversation(@PathVariable String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!conversation.hasParticipant(currentUserId)) {
            throw new RuntimeException("Access denied");
        }
        
        conversation.unmute();
        conversationRepository.save(conversation);
        
        ConversationResponse response = mapToResponse(conversation, currentUserId);
        
        return ResponseEntity.ok(ApiResponse.success("Conversation unmuted successfully", response));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteConversation(@PathVariable String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));
        
        if (!conversation.hasParticipant(currentUserId)) {
            throw new RuntimeException("Access denied");
        }
        
        conversationRepository.delete(id);
        
        return ResponseEntity.ok(ApiResponse.success("Conversation deleted successfully", "Deleted"));
    }
    
    private String getCurrentUserId(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
    
    private ConversationResponse mapToResponse(Conversation conversation, String currentUserId) {
        List<User> participants = userRepository.findByIds(conversation.getParticipants());
        
        List<ConversationResponse.ParticipantInfo> participantInfos = participants.stream()
                .map(user -> ConversationResponse.ParticipantInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .displayName(user.getDisplayName())
                        .avatar(user.getAvatar())
                        .status(user.getStatus().name())
                        .build())
                .collect(Collectors.toList());
        
        Integer unreadCount = conversation.getUnreadCount().getOrDefault(currentUserId, 0);
        
        return ConversationResponse.builder()
                .id(conversation.getId())
                .type(conversation.getType().name())
                .participants(participantInfos)
                .groupName(conversation.getGroupName())
                .groupAvatar(conversation.getGroupAvatar())
                .groupDescription(conversation.getGroupDescription())
                .createdBy(conversation.getCreatedBy())
                .unreadCount(unreadCount)
                .lastMessage(null)
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .archived(conversation.isArchived())
                .muted(conversation.isMuted())
                .build();
    }
}