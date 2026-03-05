package com.chatapp.chat_application.api.rest.message;

import com.chatapp.chat_application.application.dto.request.message.EditMessageRequest;
import com.chatapp.chat_application.application.dto.request.message.SendMessageRequest;
import com.chatapp.chat_application.application.dto.response.common.ApiResponse;
import com.chatapp.chat_application.application.dto.response.common.PageResponse;
import com.chatapp.chat_application.application.dto.response.message.MessageResponse;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.application.usecase.message.DeleteMessageUseCase;
import com.chatapp.chat_application.application.usecase.message.EditMessageUseCase;
import com.chatapp.chat_application.application.usecase.message.GetMessagesUseCase;
import com.chatapp.chat_application.application.usecase.message.MarkMessageAsReadUseCase;
import com.chatapp.chat_application.application.usecase.message.SendMessageUseCase;
import com.chatapp.chat_application.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
public class MessageController {
    
    private final SendMessageUseCase sendMessageUseCase;
    private final GetMessagesUseCase getMessagesUseCase;
    private final EditMessageUseCase editMessageUseCase;
    private final DeleteMessageUseCase deleteMessageUseCase;
    private final MarkMessageAsReadUseCase markMessageAsReadUseCase;
    private final UserRepositoryPort userRepository;
    
    @PostMapping
    public ResponseEntity<ApiResponse<MessageResponse>> sendMessage(@RequestBody SendMessageRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        request.setSenderId(currentUserId);
        
        MessageResponse response = sendMessageUseCase.execute(request);
        
        return ResponseEntity.ok(ApiResponse.success("Message sent successfully", response));
    }
    
    @GetMapping("/conversation/{conversationId}")
    public ResponseEntity<ApiResponse<PageResponse<MessageResponse>>> getMessages(
            @PathVariable String conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        PageResponse<MessageResponse> response = getMessagesUseCase.execute(conversationId, currentUserId, page, size);
        
        return ResponseEntity.ok(ApiResponse.success("Messages retrieved successfully", response));
    }
    
    @PutMapping("/{messageId}")
    public ResponseEntity<ApiResponse<MessageResponse>> editMessage(
            @PathVariable String messageId,
            @RequestBody EditMessageRequest request) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        request.setMessageId(messageId);
        request.setUserId(currentUserId);
        
        MessageResponse response = editMessageUseCase.execute(request);
        
        return ResponseEntity.ok(ApiResponse.success("Message edited successfully", response));
    }
    
    @DeleteMapping("/{messageId}")
    public ResponseEntity<ApiResponse<String>> deleteMessage(@PathVariable String messageId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        deleteMessageUseCase.execute(messageId, currentUserId);
        
        return ResponseEntity.ok(ApiResponse.success("Message deleted successfully", "Deleted"));
    }
    
    @PutMapping("/{messageId}/read")
    public ResponseEntity<ApiResponse<String>> markAsRead(@PathVariable String messageId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        markMessageAsReadUseCase.execute(messageId, currentUserId);
        
        return ResponseEntity.ok(ApiResponse.success("Message marked as read", "Success"));
    }
    
    @PutMapping("/conversation/{conversationId}/read-all")
    public ResponseEntity<ApiResponse<String>> markAllAsRead(@PathVariable String conversationId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        markMessageAsReadUseCase.executeBatch(conversationId, currentUserId);
        
        return ResponseEntity.ok(ApiResponse.success("All messages marked as read", "Success"));
    }
    
    private String getCurrentUserId(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}