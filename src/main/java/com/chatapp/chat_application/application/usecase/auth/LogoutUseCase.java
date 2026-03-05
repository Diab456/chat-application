package com.chatapp.chat_application.application.usecase.auth;

import org.springframework.stereotype.Service;

import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.CacheServicePort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.event.UserPresenceEvent;
import com.chatapp.chat_application.domain.exception.UserNotFoundException;
import com.chatapp.chat_application.domain.model.user.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogoutUseCase {

    private final UserRepositoryPort userRepository;
    private final CacheServicePort cacheService;
    private final MessageQueuePort messageQueue;

    public void execute(String userId, String token) {
        log.info("Logout request for user: {}", userId);

        validateInput(userId, token);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.byId(userId));

        user.goOffline();
        userRepository.save(user);

        invalidateTokens(userId, token);
        clearUserSession(userId);

        cacheService.delete("presence:" + userId);
        cacheService.delete("online_users:" + userId);

        publishUserOfflineEvent(userId);

        log.info("User logged out successfully: {}", user.getUsername());
    }

    private void validateInput(String userId, String token) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
        if (token == null || token.trim().isEmpty()) {
            throw new ValidationException("Token is required");
        }
    }

    private void invalidateTokens(String userId, String token) {
        long ttl = 86400L;
        cacheService.set("blacklist:" + token, "true", ttl);
        cacheService.delete("refresh_token:" + userId);
        log.debug("Tokens invalidated for user: {}", userId);
    }

    private void clearUserSession(String userId) {
        cacheService.delete("session:" + userId);
        cacheService.delete("typing:" + userId);
        log.debug("User session cleared for user: {}", userId);
    }

    private void publishUserOfflineEvent(String userId) {
        UserPresenceEvent event = UserPresenceEvent.userWentOffline(userId, null);
        messageQueue.publishPresenceEvent(event);
        log.debug("User offline event published for user: {}", userId);
    }
}