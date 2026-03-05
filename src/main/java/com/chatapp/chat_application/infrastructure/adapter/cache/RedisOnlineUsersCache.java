package com.chatapp.chat_application.infrastructure.adapter.cache;

import java.util.Collections;
import java.util.Set;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisOnlineUsersCache {
    
    private final RedisTemplate<String, String> redisTemplate;
    
    private static final String ONLINE_USERS_SET_KEY = "online_users";
    
    public void addOnlineUser(String userId) {
        if (userId != null) {
            redisTemplate.opsForSet().add(ONLINE_USERS_SET_KEY, userId);
        }
    }
    
    public void removeOnlineUser(String userId) {
        if (userId != null) {
            Object userIdObj = userId;
            redisTemplate.opsForSet().remove(ONLINE_USERS_SET_KEY, userIdObj);
        }
    }
    
    public boolean isUserOnline(String userId) {
        if (userId == null) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(ONLINE_USERS_SET_KEY, userId));
    }
    
    public Set<String> getAllOnlineUsers() {
        Set<String> members = redisTemplate.opsForSet().members(ONLINE_USERS_SET_KEY);
        return members != null ? members : Collections.emptySet();
    }
    
    public Long getOnlineUserCount() {
        return redisTemplate.opsForSet().size(ONLINE_USERS_SET_KEY);
    }
    
    public void clearAllOnlineUsers() {
        redisTemplate.delete(ONLINE_USERS_SET_KEY);
    }
    
    public void addMultipleOnlineUsers(Set<String> userIds) {
        if (userIds != null && !userIds.isEmpty()) {
            for (String userId : userIds) {
                if (userId != null) {
                    redisTemplate.opsForSet().add(ONLINE_USERS_SET_KEY, userId);
                }
            }
        }
    }
    
    public void removeMultipleOnlineUsers(Set<String> userIds) {
        if (userIds != null && !userIds.isEmpty()) {
            for (String userId : userIds) {
                if (userId != null) {
                    Object userIdObj = userId;
                    redisTemplate.opsForSet().remove(ONLINE_USERS_SET_KEY, userIdObj);
                }
            }
        }
    }
}