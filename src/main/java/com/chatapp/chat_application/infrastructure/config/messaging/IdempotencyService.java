package com.chatapp.chat_application.infrastructure.config.messaging;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class IdempotencyService {
    
    private final RedisTemplate<String, String> redisTemplate;
    
    private static final String IDEMPOTENCY_PREFIX = "idempotency:message:";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofDays(7); // 7 days retention
    
    /**
     * Check if message was already processed
     */
    public boolean isDuplicate(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            return false;
        }
        
        String key = IDEMPOTENCY_PREFIX + messageId;
        Boolean exists = redisTemplate.hasKey(key);
        
        boolean isDuplicate = Boolean.TRUE.equals(exists);
        
        if (isDuplicate) {
            log.warn("Duplicate message detected: {}", messageId);
        }
        
        return isDuplicate;
    }
    
    /**
     * Mark message as processed
     */
    public void markAsProcessed(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            log.warn("Cannot mark null/empty messageId as processed");
            return;
        }
        
        String key = IDEMPOTENCY_PREFIX + messageId;
        redisTemplate.opsForValue().set(
            key, 
            String.valueOf(System.currentTimeMillis()), 
            IDEMPOTENCY_TTL
        );
        
        log.debug("Marked message as processed: {}", messageId);
    }
    
    /**
     * Check and mark atomically (Thread-safe)
     */
    public boolean checkAndMark(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            return false;
        }
        
        String key = IDEMPOTENCY_PREFIX + messageId;
        Boolean wasAbsent = redisTemplate.opsForValue().setIfAbsent(
            key, 
            String.valueOf(System.currentTimeMillis()), 
            IDEMPOTENCY_TTL
        );
        
        if (Boolean.TRUE.equals(wasAbsent)) {
            log.debug("Message processed for first time: {}", messageId);
            return true; // Not duplicate - first time processing
        } else {
            log.warn("Duplicate message detected (atomic check): {}", messageId);
            return false; // Duplicate - already processed
        }
    }
    
    /**
     * Get processing timestamp
     */
    public Long getProcessingTimestamp(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            return null;
        }
        
        String key = IDEMPOTENCY_PREFIX + messageId;
        String timestamp = redisTemplate.opsForValue().get(key);
        
        if (timestamp != null) {
            try {
                return Long.valueOf(timestamp);
            } catch (NumberFormatException e) {
                log.error("Invalid timestamp for messageId: {}", messageId, e);
                return null;
            }
        }
        
        return null;
    }
    
    /**
     * Get TTL remaining for message
     */
    public Long getTtlSeconds(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            return null;
        }
        
        String key = IDEMPOTENCY_PREFIX + messageId;
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }
    
    /**
     * Clear processed status (for testing or manual intervention)
     */
    public void clearProcessedStatus(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            return;
        }
        
        String key = IDEMPOTENCY_PREFIX + messageId;
        Boolean deleted = redisTemplate.delete(key);
        
        if (Boolean.TRUE.equals(deleted)) {
            log.info("Cleared processed status for message: {}", messageId);
        }
    }
    
    /**
     * Clear all idempotency records (use with caution!)
     */
    public void clearAll() {
        log.warn("Clearing ALL idempotency records - use with caution!");
        
        var keys = redisTemplate.keys(IDEMPOTENCY_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            Long deleted = redisTemplate.delete(keys);
            log.info("Cleared {} idempotency records", deleted);
        }
    }
}