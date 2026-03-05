package com.chatapp.chat_application.infrastructure.adapter.cache;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.application.port.out.CacheServicePort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor

public class RedisCacheServiceAdapter implements CacheServicePort {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void set(String key, Object value, Long ttlSeconds) {
        if (key == null || value == null) return;
        try {
            String json = objectMapper.writeValueAsString(value);
            if (json == null) return;
            if (ttlSeconds != null && ttlSeconds > 0) {
                redisTemplate.opsForValue().set(key, json, ttlSeconds, TimeUnit.SECONDS);
            } else {
                redisTemplate.opsForValue().set(key, json);
            }
        } catch (JsonProcessingException e) {
            log.error("Error serializing value for key: {}", key, e);
        }
    }

    @Override
    public String get(String key) {
        if (key == null) return null;
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public <T> T get(String key, Class<T> type) {
        if (key == null || type == null) return null;
        try {
            String value = redisTemplate.opsForValue().get(key);
            if (value == null) return null;
            return objectMapper.readValue(value, type);
        } catch (JsonProcessingException e) {
            log.error("Error deserializing value for key: {}", key, e);
            return null;
        }
    }

    @Override
    public void delete(String key) {
        if (key == null) return;
        redisTemplate.delete(key);
    }

    @Override
    public boolean exists(String key) {
        if (key == null) return false;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public void addToSet(String key, String value) {
        if (key == null || value == null) return;
        redisTemplate.opsForSet().add(key, value);
    }

    @Override
    public void removeFromSet(String key, String value) {
        if (key == null || value == null) return;
        redisTemplate.opsForSet().remove(key, (Object) value);
    }

    @Override
    public Set<String> getSetMembers(String key) {
        if (key == null) return Collections.emptySet();
        Set<String> members = redisTemplate.opsForSet().members(key);
        return members != null ? members : Collections.emptySet();
    }

    @Override
    public long getSetSize(String key) {
        if (key == null) return 0;
        Long size = redisTemplate.opsForSet().size(key);
        return size != null ? size : 0;
    }
}