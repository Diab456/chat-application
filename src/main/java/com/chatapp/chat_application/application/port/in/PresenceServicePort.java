package com.chatapp.chat_application.application.port.in;

import com.chatapp.chat_application.application.dto.request.presence.TypingIndicatorRequest;
import com.chatapp.chat_application.application.dto.response.auth.UserResponse;

import java.util.List;
import java.util.Map;

public interface PresenceServicePort {
    
    void updatePresence(String userId, String status, String sessionId);
    
    void updateHeartbeat(String userId, String sessionId);
    
    void markOffline(String userId);
    
    List<UserResponse> getOnlineUsers(String userId);
    
    List<UserResponse> getAllOnlineUsers();
    
    long getOnlineUserCount();
    
    Map<String, Boolean> checkUsersOnline(List<String> userIds);
    
    void trackTypingIndicator(TypingIndicatorRequest request);
    
    void startTyping(String userId, String conversationId);
    
    void stopTyping(String userId, String conversationId);
    
    Map<String, Boolean> getTypingUsers(String conversationId);
}