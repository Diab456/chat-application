package com.chatapp.chat_application.application.port.in;

import com.chatapp.chat_application.application.dto.request.auth.LoginRequest;
import com.chatapp.chat_application.application.dto.request.auth.RegisterRequest;
import com.chatapp.chat_application.application.dto.response.auth.AuthResponse;
import com.chatapp.chat_application.application.dto.response.auth.UserResponse;

public interface AuthServicePort {
    
    UserResponse register(RegisterRequest request);
    
    AuthResponse login(LoginRequest request);
    
    AuthResponse refreshToken(String refreshToken);
    
    void logout(String userId, String token);
}