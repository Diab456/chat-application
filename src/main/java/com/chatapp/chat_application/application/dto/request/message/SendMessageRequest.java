package com.chatapp.chat_application.application.dto.request.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {
    
    private String senderId;
    private String conversationId;
    private String content;
    private String type;
    private Map<String, Object> metadata;
}