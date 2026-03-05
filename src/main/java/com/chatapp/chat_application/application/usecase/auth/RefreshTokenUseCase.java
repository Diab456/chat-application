package com.chatapp.chat_application.application.usecase.auth;

import com.chatapp.chat_application.application.dto.response.auth.AuthResponse;
import com.chatapp.chat_application.application.exception.UnauthorizedException;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.CacheServicePort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.exception.UserNotFoundException;
import com.chatapp.chat_application.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * RefreshTokenUseCase
 * Handles JWT access token refresh using refresh token
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenUseCase {
    
    private final UserRepositoryPort userRepository;
    private final CacheServicePort cacheService;
    // Note: JwtTokenProvider will be injected when infrastructure is ready
    
    @Transactional(readOnly = true)
    public AuthResponse execute(String refreshToken) {
        log.info("Attempting to refresh access token");
        
        // 1. Validate refresh token
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            throw new ValidationException("Refresh token is required");
        }
        
        // 2. Extract user ID from refresh token (placeholder)
        String userId = extractUserIdFromToken(refreshToken);
        
        // 3. Verify refresh token exists in cache
        String cachedToken = cacheService.get("refresh_token:" + userId);
        if (cachedToken == null || !cachedToken.equals(refreshToken)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }
        
        // 4. Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.byId(userId));
        
        // 5. Generate new access token
        String newAccessToken = generateAccessToken(user);
        
        log.info("Access token refreshed successfully for user: {}", user.getUsername());
        
        // 6. Return new tokens (keep same refresh token)
        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(86400L) // 24 hours
                .user(mapToUserResponse(user))
                .build();
    }
    
    private String extractUserIdFromToken(String token) {
        // Placeholder - will be replaced with actual JWT parsing
        // Format: "refresh_token_userId_timestamp"
        if (token.startsWith("refresh_token_")) {
            String[] parts = token.split("_");
            if (parts.length >= 3) {
                return parts[2];
            }
        }
        throw new UnauthorizedException("Invalid token format");
    }
    
    private String generateAccessToken(User user) {
        // Placeholder - will be replaced with actual JWT generation
        return "access_token_" + user.getId() + "_" + System.currentTimeMillis();
    }
    
    private com.chatapp.chat_application.application.dto.response.auth.UserResponse mapToUserResponse(User user) {
        return com.chatapp.chat_application.application.dto.response.auth.UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .avatar(user.getAvatar())
                .status(user.getStatus().name())
                .lastSeen(user.getLastSeen())
                .createdAt(user.getCreatedAt())
                .build();
    }
}