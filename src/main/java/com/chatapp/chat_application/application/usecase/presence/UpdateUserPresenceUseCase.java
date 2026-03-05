package com.chatapp.chat_application.application.usecase.presence;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.CacheServicePort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.event.UserPresenceEvent;
import com.chatapp.chat_application.domain.exception.UserNotFoundException;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.model.user.UserPresence;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.domain.service.PresenceDomainService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateUserPresenceUseCase {
    
    private final UserRepositoryPort userRepository;
    private final CacheServicePort cacheService;
    private final MessageQueuePort messageQueue;
    private final PresenceDomainService presenceDomainService;
    
    private static final long PRESENCE_TTL_SECONDS = 300L;
    private static final String PRESENCE_KEY_PREFIX = "presence:";
    private static final String ONLINE_USERS_SET_KEY = "online_users";
    
    @Transactional
    public void execute(String userId, String status, String sessionId) {
        log.debug("Updating presence for user {} with status {}", userId, status);
        
        validateInput(userId, status, sessionId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.byId(userId));
        
        UserStatus userStatus = parseStatus(status);
        
        UserPresence presence = getOrCreatePresence(userId, sessionId);
        
        String previousStatus = presence.getStatus().name();
        
        updatePresence(presence, userStatus);
        
        if (!presenceDomainService.isValidPresence(presence)) {
            throw new ValidationException("Invalid presence data");
        }
        
        storePresenceInCache(userId, presence);
        
        updateUserStatus(user, userStatus);
        
        manageOnlineUsersSet(userId, userStatus);
        
        if (!previousStatus.equals(userStatus.name())) {
            publishPresenceEvent(userId, previousStatus, userStatus.name(), sessionId);
        }
        
        log.debug("Presence updated successfully for user {}", userId);
    }
    
    public void executeHeartbeat(String userId, String sessionId) {
        log.trace("Heartbeat received for user {}", userId);
        
        validateUserId(userId);
        
        UserPresence presence = getPresenceFromCache(userId);
        
        if (presence == null) {
            execute(userId, UserStatus.ONLINE.name(), sessionId);
            return;
        }
        
        if (!presenceDomainService.shouldUpdatePresence(presence)) {
            log.trace("Skipping heartbeat update (too soon)");
            return;
        }
        
        presence.updateHeartbeat();
        
        storePresenceInCache(userId, presence);
    }
    
    @Transactional
    public void executeOffline(String userId) {
        log.info("Marking user {} as offline", userId);
        
        validateUserId(userId);
        
        UserPresence presence = getPresenceFromCache(userId);
        
        if (presence != null) {
            String previousStatus = presence.getStatus().name();
            
            presence.markOffline();
            
            storePresenceInCache(userId, presence);
            
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                user.goOffline();
                userRepository.save(user);
            }
            
            cacheService.removeFromSet(ONLINE_USERS_SET_KEY, userId);
            
            if (!previousStatus.equals(UserStatus.OFFLINE.name())) {
                publishPresenceEvent(userId, previousStatus, UserStatus.OFFLINE.name(), null);
            }
        }
    }
    
    private void validateInput(String userId, String status, String sessionId) {
        validateUserId(userId);
        
        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("Status is required");
        }
        
        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new ValidationException("Session ID is required");
        }
        
        if (!presenceDomainService.isValidSessionId(sessionId)) {
            throw new ValidationException("Invalid session ID format");
        }
    }
    
    private void validateUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
    }
    
    private UserStatus parseStatus(String status) {
        try {
            return UserStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid status: " + status);
        }
    }
    
    private UserPresence getOrCreatePresence(String userId, String sessionId) {
        UserPresence presence = getPresenceFromCache(userId);
        
        if (presence == null) {
            presence = UserPresence.builder()
                    .userId(userId)
                    .status(UserStatus.OFFLINE)
                    .sessionId(sessionId)
                    .connectedAt(LocalDateTime.now())
                    .lastHeartbeat(LocalDateTime.now())
                    .build();
        }
        
        return presence;
    }
    
    private UserPresence getPresenceFromCache(String userId) {
        String cacheKey = PRESENCE_KEY_PREFIX + userId;
        return cacheService.get(cacheKey, UserPresence.class);
    }
    
    private void updatePresence(UserPresence presence, UserStatus status) {
        presence.setStatus(status);
        presence.updateHeartbeat();
        
        switch (status) {
            case ONLINE -> presence.markOnline();
            case OFFLINE -> presence.markOffline();
            case AWAY -> presence.markAway();
            case BUSY, DO_NOT_DISTURB -> {
                presence.setStatus(status);
                presence.updateHeartbeat();
            }
        }
    }
    
    private void storePresenceInCache(String userId, UserPresence presence) {
        String cacheKey = PRESENCE_KEY_PREFIX + userId;
        cacheService.set(cacheKey, presence, PRESENCE_TTL_SECONDS);
    }
    
    private void updateUserStatus(User user, UserStatus status) {
        boolean statusChanged = switch (status) {
            case ONLINE -> {
                if (!user.isOnline()) {
                    user.goOnline();
                    yield true;
                }
                yield false;
            }
            case OFFLINE -> {
                if (user.getStatus() != UserStatus.OFFLINE) {
                    user.goOffline();
                    yield true;
                }
                yield false;
            }
            case AWAY -> {
                if (user.getStatus() != UserStatus.AWAY) {
                    user.updateStatus(UserStatus.AWAY);
                    yield true;
                }
                yield false;
            }
            case BUSY, DO_NOT_DISTURB -> {
                if (user.getStatus() != status) {
                    user.updateStatus(status);
                    yield true;
                }
                yield false;
            }
        };
        
        if (statusChanged) {
            userRepository.save(user);
        }
    }
    
    private void manageOnlineUsersSet(String userId, UserStatus status) {
        if (status == UserStatus.ONLINE) {
            cacheService.addToSet(ONLINE_USERS_SET_KEY, userId);
        } else {
            cacheService.removeFromSet(ONLINE_USERS_SET_KEY, userId);
        }
    }
    
    private void publishPresenceEvent(String userId, String previousStatus,
                                     String currentStatus, String sessionId) {
        UserPresenceEvent event = UserPresenceEvent.create(
                userId,
                previousStatus,
                currentStatus,
                sessionId
        );
        
        messageQueue.publishPresenceEvent(event);
        
        log.debug("Published presence event for user {}: {} -> {}",
                userId, previousStatus, currentStatus);
    }
}