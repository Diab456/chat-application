package com.chatapp.chat_application.application.dto.response.message;

import java.time.LocalDateTime;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Message response object")
public class MessageResponse {
    
    @Schema(description = "Message unique identifier", example = "msg123")
    private String id;
    
    @Schema(description = "Conversation ID", example = "conv456")
    private String conversationId;
    
    @Schema(description = "Sender user ID", example = "user789")
    private String senderId;
    
    @Schema(description = "Sender display name", example = "John Doe")
    private String senderName;
    
    @Schema(description = "Sender avatar URL", example = "https://example.com/avatar.jpg")
    private String senderAvatar;
    
    @Schema(description = "Recipient user ID", example = "user012")
    private String recipientId;
    
    @Schema(description = "Message content", example = "Hello, how are you?")
    private String content;
    
    @Schema(description = "Message type", example = "TEXT", allowableValues = {"TEXT", "IMAGE", "FILE", "VIDEO", "AUDIO"})
    private String type;
    
    @Schema(description = "Message status", example = "DELIVERED", allowableValues = {"SENT", "DELIVERED", "READ"})
    private String status;
    
    @Schema(description = "Additional metadata", implementation = Map.class, example = "{\"fileUrl\": \"https://example.com/file.pdf\"}")
    private Map<String, Object> metadata;
    
    @Schema(description = "Creation timestamp", example = "2026-02-23T17:00:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Last update timestamp", example = "2026-02-23T17:05:00")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Delivery timestamp", example = "2026-02-23T17:00:05")
    private LocalDateTime deliveredAt;
    
    @Schema(description = "Read timestamp", example = "2026-02-23T17:00:10")
    private LocalDateTime readAt;
    
    @Schema(description = "Whether message was edited", example = "false")
    private boolean edited;
    
    @Schema(description = "Edit timestamp", example = "2026-02-23T17:10:00")
    private LocalDateTime editedAt;
}