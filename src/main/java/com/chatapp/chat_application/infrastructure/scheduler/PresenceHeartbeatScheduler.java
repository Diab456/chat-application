package com.chatapp.chat_application.infrastructure.scheduler;

import java.util.Set;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.domain.model.user.UserPresence;
import com.chatapp.chat_application.domain.service.PresenceDomainService;
import com.chatapp.chat_application.infrastructure.adapter.cache.RedisUserPresenceCache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class PresenceHeartbeatScheduler {
    
    private final RedisUserPresenceCache presenceCache;
    private final PresenceDomainService presenceDomainService;
    
    @Scheduled(fixedRate = 60000)
    public void checkStalePresences() {
        log.debug("Running stale presence check");
        
        try {
            Set<String> allPresenceKeys = getAllPresenceKeys();
            
            for (String userId : allPresenceKeys) {
                UserPresence presence = presenceCache.getPresence(userId);
                
                if (presence != null && !presenceDomainService.isPresenceActive(presence)) {
                    log.info("Marking stale presence as offline for user: {}", userId);
                    presenceCache.deletePresence(userId);
                }
            }
        } catch (Exception e) {
            log.error("Error checking stale presences", e);
        }
    }
    
    @Scheduled(fixedRate = 300000)
    public void cleanupExpiredPresences() {
        log.debug("Running expired presence cleanup");
        
        try {
            Set<String> allPresenceKeys = getAllPresenceKeys();
            
            for (String userId : allPresenceKeys) {
                Long ttl = presenceCache.getTtl(userId);
                
                if (ttl != null && ttl <= 0) {
                    log.info("Removing expired presence for user: {}", userId);
                    presenceCache.deletePresence(userId);
                }
            }
        } catch (Exception e) {
            log.error("Error cleaning up expired presences", e);
        }
    }
    
    private Set<String> getAllPresenceKeys() {
        return Set.of();
    }
}