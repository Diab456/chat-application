package com.chatapp.chat_application.domain.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.chatapp.chat_application.domain.model.user.UserPresence;
import com.chatapp.chat_application.domain.model.user.UserStatus;

@Service
public class PresenceDomainService {
    
    private static final long DEFAULT_HEARTBEAT_TIMEOUT_MINUTES = 5;
    private static final long DEFAULT_AWAY_TIMEOUT_MINUTES = 10;
    private static final long DEFAULT_OFFLINE_TIMEOUT_MINUTES = 15;
    
    // ========== NEW METHODS FOR TESTS ==========
    
    public UserStatus determineStatus(LocalDateTime lastSeen) {
        if (lastSeen == null) {
            return UserStatus.OFFLINE;
        }
        
        LocalDateTime now = LocalDateTime.now();
        long minutesSinceLastSeen = Duration.between(lastSeen, now).toMinutes();
        
        if (minutesSinceLastSeen < 2) {
            return UserStatus.ONLINE;
        }
        
        if (minutesSinceLastSeen < DEFAULT_AWAY_TIMEOUT_MINUTES) {
            return UserStatus.AWAY;
        }
        
        return UserStatus.OFFLINE;
    }
    
    public boolean isUserActive(LocalDateTime lastSeen) {
        if (lastSeen == null) {
            return false;
        }
        
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        return lastSeen.isAfter(fiveMinutesAgo);
    }
    
    public String getLastSeenText(LocalDateTime lastSeen) {
        if (lastSeen == null) {
            return "Unknown";
        }
        
        LocalDateTime now = LocalDateTime.now();
        long seconds = Duration.between(lastSeen, now).getSeconds();
        
        if (seconds < 60) {
            return "Just now";
        }
        
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + (minutes == 1 ? " minute ago" : " minutes ago");
        }
        
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        }
        
        long days = hours / 24;
        return days + (days == 1 ? " day ago" : " days ago");
    }
    
    // ========== EXISTING METHODS ==========
    
    public boolean isPresenceActive(UserPresence presence) {
        return isPresenceActive(presence, DEFAULT_HEARTBEAT_TIMEOUT_MINUTES);
    }
    
    public boolean isPresenceActive(UserPresence presence, long timeoutMinutes) {
        if (presence == null) {
            return false;
        }
        
        return presence.isActive(timeoutMinutes);
    }
    
    public UserStatus determineStatusFromPresence(UserPresence presence) {
        if (presence == null || presence.getLastHeartbeat() == null) {
            return UserStatus.OFFLINE;
        }
        
        long minutesSinceHeartbeat = presence.getSecondsSinceLastHeartbeat() / 60;
        
        if (minutesSinceHeartbeat < 2) {
            return UserStatus.ONLINE;
        }
        
        if (minutesSinceHeartbeat < DEFAULT_AWAY_TIMEOUT_MINUTES) {
            return UserStatus.AWAY;
        }
        
        return UserStatus.OFFLINE;
    }
    
    public boolean shouldUpdatePresence(UserPresence presence) {
        if (presence == null || presence.getLastHeartbeat() == null) {
            return true;
        }
        
        return presence.getSecondsSinceLastHeartbeat() > 30;
    }
    
    public boolean shouldMarkAsAway(UserPresence presence) {
        if (presence == null || !presence.isOnline()) {
            return false;
        }
        
        long minutesSinceHeartbeat = presence.getSecondsSinceLastHeartbeat() / 60;
        return minutesSinceHeartbeat >= DEFAULT_AWAY_TIMEOUT_MINUTES;
    }
    
    public boolean shouldMarkAsOffline(UserPresence presence) {
        if (presence == null) {
            return true;
        }
        
        long minutesSinceHeartbeat = presence.getSecondsSinceLastHeartbeat() / 60;
        return minutesSinceHeartbeat >= DEFAULT_OFFLINE_TIMEOUT_MINUTES;
    }
    
    public boolean isValidPresence(UserPresence presence) {
        if (presence == null || !presence.isValid()) {
            return false;
        }
        
        return presence.getLastHeartbeat() != null && 
               !presence.getLastHeartbeat().isAfter(LocalDateTime.now());
    }
    
    public List<UserPresence> filterActivePresences(List<UserPresence> presences) {
        if (presences == null) {
            return List.of();
        }
        
        return presences.stream()
                .filter(this::isPresenceActive)
                .toList();
    }
    
    public List<UserPresence> filterOnlinePresences(List<UserPresence> presences) {
        if (presences == null) {
            return List.of();
        }
        
        return presences.stream()
                .filter(p -> p.getStatus() == UserStatus.ONLINE)
                .toList();
    }
    
    public List<String> getOnlineUserIds(List<UserPresence> presences) {
        if (presences == null) {
            return List.of();
        }
        
        return presences.stream()
                .filter(this::isPresenceActive)
                .filter(UserPresence::isOnline)
                .map(UserPresence::getUserId)
                .toList();
    }
    
    public Map<UserStatus, List<UserPresence>> groupByStatus(List<UserPresence> presences) {
        if (presences == null) {
            return Map.of();
        }
        
        return presences.stream()
                .collect(Collectors.groupingBy(UserPresence::getStatus));
    }
    
    public long countActiveUsers(List<UserPresence> presences) {
        if (presences == null) {
            return 0;
        }
        
        return presences.stream()
                .filter(this::isPresenceActive)
                .count();
    }
    
    public long countOnlineUsers(List<UserPresence> presences) {
        if (presences == null) {
            return 0;
        }
        
        return presences.stream()
                .filter(this::isPresenceActive)
                .filter(UserPresence::isOnline)
                .count();
    }
    
    public boolean isUserTyping(UserPresence presence, LocalDateTime lastTypingActivity) {
        if (presence == null || lastTypingActivity == null) {
            return false;
        }
        
        if (!presence.isOnline()) {
            return false;
        }
        
        LocalDateTime fiveSecondsAgo = LocalDateTime.now().minusSeconds(5);
        return lastTypingActivity.isAfter(fiveSecondsAgo);
    }
    
    public double calculateUptimePercentage(UserPresence presence, LocalDateTime since) {
        if (presence == null || since == null) {
            return 0.0;
        }
        
        long totalMinutes = Duration.between(since, LocalDateTime.now()).toMinutes();
        
        if (totalMinutes == 0) {
            return 0.0;
        }
        
        long estimatedOnlineMinutes = Math.min(totalMinutes, 
            (presence.getConnectedAt() != null) 
                ? Duration.between(presence.getConnectedAt(), LocalDateTime.now()).toMinutes() 
                : 0
        );
        
        return Math.min(100.0, (estimatedOnlineMinutes * 100.0) / totalMinutes);
    }
    
    public boolean needsCleanup(UserPresence presence, int maxInactiveHours) {
        if (presence == null || presence.getLastHeartbeat() == null) {
            return true;
        }
        
        LocalDateTime threshold = LocalDateTime.now().minusHours(maxInactiveHours);
        return presence.getLastHeartbeat().isBefore(threshold);
    }
    
    public boolean isValidSessionId(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return false;
        }
        
        return sessionId.length() >= 32;
    }
    
    public void updateStalePresences(List<UserPresence> presences) {
        if (presences == null) {
            return;
        }
        
        for (UserPresence presence : presences) {
            if (shouldMarkAsOffline(presence)) {
                presence.markOffline();
            } else if (shouldMarkAsAway(presence)) {
                presence.markAway();
            }
        }
    }
    
    public UserPresence findByUserId(List<UserPresence> presences, String userId) {
        if (presences == null || userId == null) {
            return null;
        }
        
        return presences.stream()
                .filter(p -> p.getUserId().equals(userId))
                .findFirst()
                .orElse(null);
    }
    
    public boolean areUsersOnline(List<UserPresence> presences, List<String> userIds) {
        if (presences == null || userIds == null) {
            return false;
        }
        
        List<String> onlineUserIds = getOnlineUserIds(presences);
        return onlineUserIds.containsAll(userIds);
    }
}