package com.chatapp.chat_application.api;

import com.chatapp.chat_application.api.rest.auth.AuthController;
import com.chatapp.chat_application.application.dto.request.auth.LoginRequest;
import com.chatapp.chat_application.application.dto.request.auth.RegisterRequest;
import com.chatapp.chat_application.application.dto.response.auth.AuthResponse;
import com.chatapp.chat_application.application.dto.response.auth.UserResponse;
import com.chatapp.chat_application.application.usecase.auth.LoginUseCase;
import com.chatapp.chat_application.application.usecase.auth.RegisterUserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    
    @Mock
    private RegisterUserUseCase registerUserUseCase;
    
    @Mock
    private LoginUseCase loginUseCase;
    
    @InjectMocks
    private AuthController authController;
    
    @BeforeEach
    public void setUp() {
    }
    
    @Test
    void testRegister() {
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("Password123!")
                .displayName("Test User")
                .build();
        
        UserResponse response = UserResponse.builder()
                .id("user123")
                .username("testuser")
                .email("test@example.com")
                .displayName("Test User")
                .status("ONLINE")
                .createdAt(LocalDateTime.now())
                .build();
        
        when(registerUserUseCase.execute(any(RegisterRequest.class))).thenReturn(response);
        
        ResponseEntity<?> result = authController.register(request);
        
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }
    
    @Test
    void testLogin() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("Password123!")
                .build();
        
        UserResponse userResponse = UserResponse.builder()
                .id("user123")
                .username("testuser")
                .email("test@example.com")
                .build();
        
        AuthResponse response = AuthResponse.builder()
                .accessToken("access_token")
                .refreshToken("refresh_token")
                .tokenType("Bearer")
                .expiresIn(86400L)
                .user(userResponse)
                .build();
        
        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(response);
        
        ResponseEntity<?> result = authController.login(request);
        
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }
}