package com.chatapp.chat_application.application.port.in;

import com.chatapp.chat_application.application.dto.request.message.EditMessageRequest;
import com.chatapp.chat_application.application.dto.request.message.SendMessageRequest;
import com.chatapp.chat_application.application.dto.response.common.PageResponse;
import com.chatapp.chat_application.application.dto.response.message.MessageResponse;

public interface MessageServicePort {
    
    MessageResponse sendMessage(SendMessageRequest request);
    
    PageResponse<MessageResponse> getMessages(String conversationId, String userId, int page, int size);
    
    void markMessageAsRead(String messageId, String userId);
    
    void markAllAsRead(String conversationId, String userId);
    
    void deleteMessage(String messageId, String userId);
    
    MessageResponse editMessage(EditMessageRequest request);
}