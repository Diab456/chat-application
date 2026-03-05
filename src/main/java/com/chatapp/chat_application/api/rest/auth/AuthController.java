package com.chatapp.chat_application.api.rest.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chatapp.chat_application.application.dto.request.auth.LoginRequest;
import com.chatapp.chat_application.application.dto.request.auth.RegisterRequest;
import com.chatapp.chat_application.application.dto.response.auth.AuthResponse;
import com.chatapp.chat_application.application.dto.response.auth.UserResponse;
import com.chatapp.chat_application.application.dto.response.common.ApiResponse;
import com.chatapp.chat_application.application.usecase.auth.LoginUseCase;
import com.chatapp.chat_application.application.usecase.auth.LogoutUseCase;
import com.chatapp.chat_application.application.usecase.auth.RefreshTokenUseCase;
import com.chatapp.chat_application.application.usecase.auth.RegisterUserUseCase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@RequestBody RegisterRequest request) {
        UserResponse response = registerUserUseCase.execute(request);
        return ResponseEntity.ok(ApiResponse.success("User registered successfully", response));
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        AuthResponse response = loginUseCase.execute(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
    
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@RequestBody String refreshToken) {
        AuthResponse response = refreshTokenUseCase.execute(refreshToken);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }
    
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader("Authorization") String token,
                                                     @RequestHeader("User-Id") String userId) {
        String jwt = token.startsWith("Bearer ") ? token.substring(7) : token;
        logoutUseCase.execute(userId, jwt);
        return ResponseEntity.ok(ApiResponse.success("Logout successful", null));
    }
}