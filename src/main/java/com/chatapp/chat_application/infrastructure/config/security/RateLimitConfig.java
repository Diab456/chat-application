package com.chatapp.chat_application.infrastructure.config.security;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;

@Configuration
public class RateLimitConfig {
    
    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();
    
    @Bean
    public Bucket loginRateLimitBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(5)
                .refillIntervally(5, Duration.ofMinutes(1))
                .build();
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
    
    @Bean
    public Bucket messageRateLimitBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(100)
                .refillIntervally(100, Duration.ofMinutes(1))
                .build();
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
    
    @Bean
    public Bucket apiRateLimitBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(1000)
                .refillIntervally(1000, Duration.ofHours(1))
                .build();
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
    
    public Bucket resolveBucket(String key, BucketType type) {
        return cache.computeIfAbsent(key, k -> {
            return switch (type) {
                case LOGIN -> loginRateLimitBucket();
                case MESSAGE -> messageRateLimitBucket();
                case API -> apiRateLimitBucket();
            };
        });
    }
    
    public enum BucketType {
        LOGIN, MESSAGE, API
    }
}