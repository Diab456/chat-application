package com.chatapp.chat_application.infrastructure.adapter.cache;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisTypingIndicatorCache {
    
    private final RedisTemplate<String, String> redisTemplate;
    
    private static final String TYPING_KEY_PREFIX = "typing:";
    private static final long TYPING_TTL_SECONDS = 5L;
    
    public void setTyping(String conversationId, String userId, boolean isTyping) {
        if (conversationId == null || userId == null) {
            return;
        }
        String key = buildTypingKey(conversationId, userId);
        if (key != null) {
            if (isTyping) {
                redisTemplate.opsForValue().set(key, "true", TYPING_TTL_SECONDS, TimeUnit.SECONDS);
            } else {
                redisTemplate.delete(key);
            }
        }
    }
    
    public boolean isTyping(String conversationId, String userId) {
        if (conversationId == null || userId == null) {
            return false;
        }
        String key = buildTypingKey(conversationId, userId);
        return key != null && Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    public void clearTyping(String conversationId, String userId) {
        if (conversationId == null || userId == null) {
            return;
        }
        String key = buildTypingKey(conversationId, userId);
        if (key != null) {
            redisTemplate.delete(key);
        }
    }
    
    public Map<String, Boolean> getTypingUsers(String conversationId) {
        if (conversationId == null) {
            return Collections.emptyMap();
        }
        String pattern = TYPING_KEY_PREFIX + conversationId + ":*";
        Set<String> keys = redisTemplate.keys(pattern);
        
        Map<String, Boolean> typingUsers = new HashMap<>();
        if (keys != null) {
            for (String key : keys) {
                String userId = extractUserIdFromKey(key, conversationId);
                if (userId != null) {
                    typingUsers.put(userId, true);
                }
            }
        }
        return typingUsers;
    }
    
    public void clearAllTypingForConversation(String conversationId) {
        if (conversationId == null) {
            return;
        }
        String pattern = TYPING_KEY_PREFIX + conversationId + ":*";
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
    
    public void clearAllTypingForUser(String userId) {
        if (userId == null) {
            return;
        }
        String pattern = TYPING_KEY_PREFIX + "*:" + userId;
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
    
    private String buildTypingKey(String conversationId, String userId) {
        if (conversationId == null || userId == null) {
            return null;
        }
        return TYPING_KEY_PREFIX + conversationId + ":" + userId;
    }
    
    private String extractUserIdFromKey(String key, String conversationId) {
        if (key == null || conversationId == null) {
            return null;
        }
        String prefix = TYPING_KEY_PREFIX + conversationId + ":";
        return key.substring(prefix.length());
    }
}