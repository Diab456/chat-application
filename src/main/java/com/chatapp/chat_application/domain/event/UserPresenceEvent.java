package com.chatapp.chat_application.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * UserPresenceEvent
 * Domain event triggered when user presence status changes
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPresenceEvent {
    
    private String eventId;
    private String userId;
    private String previousStatus;
    private String currentStatus;
    private String sessionId;
    private LocalDateTime timestamp;
    private LocalDateTime occurredAt;
    
    public static UserPresenceEvent create(String userId, String previousStatus, 
                                          String currentStatus, String sessionId) {
        return UserPresenceEvent.builder()
                .eventId(java.util.UUID.randomUUID().toString())
                .userId(userId)
                .previousStatus(previousStatus)
                .currentStatus(currentStatus)
                .sessionId(sessionId)
                .timestamp(LocalDateTime.now())
                .occurredAt(LocalDateTime.now())
                .build();
    }
    
    public static UserPresenceEvent userWentOnline(String userId, String sessionId) {
        return create(userId, "OFFLINE", "ONLINE", sessionId);
    }
    
    public static UserPresenceEvent userWentOffline(String userId, String sessionId) {
        return create(userId, "ONLINE", "OFFLINE", sessionId);
    }
    
    public static UserPresenceEvent userWentAway(String userId, String sessionId) {
        return create(userId, "ONLINE", "AWAY", sessionId);
    }
}