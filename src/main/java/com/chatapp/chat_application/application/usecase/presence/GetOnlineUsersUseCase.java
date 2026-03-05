package com.chatapp.chat_application.application.usecase.presence;

import com.chatapp.chat_application.application.dto.response.auth.UserResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.CacheServicePort;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.model.user.UserPresence;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.domain.service.PresenceDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * GetOnlineUsersUseCase
 * Retrieves list of online users with filtering options
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetOnlineUsersUseCase {
    
    private final UserRepositoryPort userRepository;
    private final ConversationRepositoryPort conversationRepository;
    private final CacheServicePort cacheService;
    private final PresenceDomainService presenceDomainService;
    
    private static final String PRESENCE_KEY_PREFIX = "presence:";
    private static final String ONLINE_USERS_SET_KEY = "online_users";
    
    @Transactional(readOnly = true)
    public List<UserResponse> execute(String userId) {
        log.info("Fetching online users for user {}", userId);
        
        // 1. Validate input
        validateUserId(userId);
        
        // 2. Get all online user IDs from cache
        Set<String> onlineUserIds = getOnlineUserIdsFromCache();
        
        if (onlineUserIds.isEmpty()) {
            log.info("No online users found");
            return Collections.emptyList();
        }
        
        // 3. Get user's conversation participants (contacts)
        Set<String> contactIds = getUserContacts(userId);
        
        // 4. Filter online users to only contacts
        Set<String> onlineContactIds = onlineUserIds.stream()
                .filter(contactIds::contains)
                .collect(Collectors.toSet());
        
        if (onlineContactIds.isEmpty()) {
            log.info("No online contacts found for user {}", userId);
            return Collections.emptyList();
        }
        
        // 5. Load presences for validation
        Map<String, UserPresence> presences = loadPresences(onlineContactIds);
        
        // 6. Filter out stale presences
        Set<String> activeUserIds = presences.entrySet().stream()
                .filter(entry -> presenceDomainService.isPresenceActive(entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        
        if (activeUserIds.isEmpty()) {
            log.info("No active online users found");
            return Collections.emptyList();
        }
        
        // 7. Load user details
        List<User> users = userRepository.findByIds(new ArrayList<>(activeUserIds));
        
        // 8. Map to response with presence info
        List<UserResponse> responses = users.stream()
                .map(user -> mapToResponse(user, presences.get(user.getId())))
                .sorted(Comparator.comparing(UserResponse::getDisplayName))
                .collect(Collectors.toList());
        
        log.info("Found {} online contacts for user {}", responses.size(), userId);
        
        return responses;
    }
    
    /**
     * Get all online users (no filtering by contacts)
     */
    @Transactional(readOnly = true)
    public List<UserResponse> executeAll() {
        log.info("Fetching all online users");
        
        // Get all online user IDs
        Set<String> onlineUserIds = getOnlineUserIdsFromCache();
        
        if (onlineUserIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        // Load presences
        Map<String, UserPresence> presences = loadPresences(onlineUserIds);
        
        // Filter active
        Set<String> activeUserIds = presences.entrySet().stream()
                .filter(entry -> presenceDomainService.isPresenceActive(entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        
        if (activeUserIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        // Load users
        List<User> users = userRepository.findByIds(new ArrayList<>(activeUserIds));
        
        return users.stream()
                .map(user -> mapToResponse(user, presences.get(user.getId())))
                .sorted(Comparator.comparing(UserResponse::getDisplayName))
                .collect(Collectors.toList());
    }
    
    /**
     * Get users by specific status
     */
    @Transactional(readOnly = true)
    public List<UserResponse> executeByStatus(String userId, UserStatus status) {
        log.info("Fetching users with status {} for user {}", status, userId);
        
        validateUserId(userId);
        
        // Get all online user IDs
        Set<String> onlineUserIds = getOnlineUserIdsFromCache();
        
        // Get contacts
        Set<String> contactIds = getUserContacts(userId);
        
        // Filter to contacts
        Set<String> onlineContactIds = onlineUserIds.stream()
                .filter(contactIds::contains)
                .collect(Collectors.toSet());
        
        if (onlineContactIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        // Load presences
        Map<String, UserPresence> presences = loadPresences(onlineContactIds);
        
        // Filter by status
        Set<String> usersByStatus = presences.entrySet().stream()
                .filter(entry -> entry.getValue().getStatus() == status)
                .filter(entry -> presenceDomainService.isPresenceActive(entry.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        
        if (usersByStatus.isEmpty()) {
            return Collections.emptyList();
        }
        
        // Load users
        List<User> users = userRepository.findByIds(new ArrayList<>(usersByStatus));
        
        return users.stream()
                .map(user -> mapToResponse(user, presences.get(user.getId())))
                .sorted(Comparator.comparing(UserResponse::getDisplayName))
                .collect(Collectors.toList());
    }
    
    /**
     * Get online user count
     */
    public long executeCount() {
        Set<String> onlineUserIds = getOnlineUserIdsFromCache();
        
        if (onlineUserIds.isEmpty()) {
            return 0;
        }
        
        // Load presences
        Map<String, UserPresence> presences = loadPresences(onlineUserIds);
        
        // Count active presences
        return presences.values().stream()
                .filter(presenceDomainService::isPresenceActive)
                .count();
    }
    
    /**
     * Check if specific users are online
     */
    public Map<String, Boolean> executeCheckUsers(List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        
        Set<String> onlineUserIds = getOnlineUserIdsFromCache();
        Map<String, UserPresence> presences = loadPresences(new HashSet<>(userIds));
        
        Map<String, Boolean> result = new HashMap<>();
        for (String userId : userIds) {
            UserPresence presence = presences.get(userId);
            boolean isOnline = onlineUserIds.contains(userId) && 
                             presence != null && 
                             presenceDomainService.isPresenceActive(presence);
            result.put(userId, isOnline);
        }
        
        return result;
    }
    
    private void validateUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
    }
    
    private Set<String> getOnlineUserIdsFromCache() {
        Set<String> onlineUsers = cacheService.getSetMembers(ONLINE_USERS_SET_KEY);
        return onlineUsers != null ? onlineUsers : Collections.emptySet();
    }
    
    private Set<String> getUserContacts(String userId) {
        // Get all conversations where user is participant
        List<Conversation> conversations = conversationRepository.findByUserId(userId, 0, 1000);
        
        Set<String> contactIds = new HashSet<>();
        for (Conversation conversation : conversations) {
            if (conversation.getParticipants() != null) {
                contactIds.addAll(conversation.getParticipants());
            }
        }
        
        // Remove self
        contactIds.remove(userId);
        
        return contactIds;
    }
    
    private Map<String, UserPresence> loadPresences(Set<String> userIds) {
        Map<String, UserPresence> presences = new HashMap<>();
        
        for (String userId : userIds) {
            String cacheKey = PRESENCE_KEY_PREFIX + userId;
            UserPresence presence = cacheService.get(cacheKey, UserPresence.class);
            if (presence != null) {
                presences.put(userId, presence);
            }
        }
        
        return presences;
    }
    
    private UserResponse mapToResponse(User user, UserPresence presence) {
        UserResponse.UserResponseBuilder builder = UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .avatar(user.getAvatar())
                .status(user.getStatus().name())
                .lastSeen(user.getLastSeen())
                .createdAt(user.getCreatedAt());
        
        // Add presence information if available
        if (presence != null) {
            builder.isOnline(presence.isOnline())
                   .lastHeartbeat(presence.getLastHeartbeat());
        }
        
        return builder.build();
    }
}