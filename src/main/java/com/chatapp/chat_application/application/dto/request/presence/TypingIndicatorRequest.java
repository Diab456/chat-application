package com.chatapp.chat_application.application.dto.request.presence;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TypingIndicatorRequest {
    
    private String userId;
    private String conversationId;
    private boolean isTyping;
}