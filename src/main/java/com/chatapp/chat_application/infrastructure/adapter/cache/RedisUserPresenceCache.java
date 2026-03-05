package com.chatapp.chat_application.infrastructure.adapter.cache;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.domain.model.user.UserPresence;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisUserPresenceCache {
    
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    
    private static final String PRESENCE_KEY_PREFIX = "presence:";
    private static final long DEFAULT_TTL_SECONDS = 300L;
    
    public void setPresence(String userId, UserPresence presence, long ttlSeconds) {
        if (userId == null || presence == null) {
            return;
        }
        try {
            String key = PRESENCE_KEY_PREFIX + userId;
            String value = objectMapper.writeValueAsString(presence);
            if (value != null) {
                redisTemplate.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
            }
        } catch (JsonProcessingException e) {
            log.error("Error serializing presence for user: {}", userId, e);
        }
    }
    
    public void setPresence(String userId, UserPresence presence) {
        setPresence(userId, presence, DEFAULT_TTL_SECONDS);
    }
    
    public UserPresence getPresence(String userId) {
        if (userId == null) {
            return null;
        }
        try {
            String key = PRESENCE_KEY_PREFIX + userId;
            String value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                return objectMapper.readValue(value, UserPresence.class);
            }
        } catch (JsonProcessingException e) {
            log.error("Error deserializing presence for user: {}", userId, e);
        }
        return null;
    }
    
    public void deletePresence(String userId) {
        if (userId == null) {
            return;
        }
        String key = PRESENCE_KEY_PREFIX + userId;
        redisTemplate.delete(key);
    }
    
    public boolean hasPresence(String userId) {
        if (userId == null) {
            return false;
        }
        String key = PRESENCE_KEY_PREFIX + userId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    public Map<String, UserPresence> getMultiplePresences(Set<String> userIds) {
        Map<String, UserPresence> presences = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return presences;
        }
        for (String userId : userIds) {
            UserPresence presence = getPresence(userId);
            if (presence != null) {
                presences.put(userId, presence);
            }
        }
        return presences;
    }
    
    public void refreshTtl(String userId, long ttlSeconds) {
        if (userId == null) {
            return;
        }
        String key = PRESENCE_KEY_PREFIX + userId;
        Duration duration = Duration.ofSeconds(ttlSeconds);
        if (duration != null) {
            redisTemplate.expire(key, duration);
        }
    }
    
    public Long getTtl(String userId) {
        if (userId == null) {
            return null;
        }
        String key = PRESENCE_KEY_PREFIX + userId;
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }
}