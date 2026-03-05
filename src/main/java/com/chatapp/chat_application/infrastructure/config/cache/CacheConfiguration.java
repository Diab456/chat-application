package com.chatapp.chat_application.infrastructure.config.cache;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
@EnableCaching
@SuppressWarnings({"null", "NullableProblems"})
public class CacheConfiguration {
    
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory, ObjectMapper objectMapper) {
        
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(1))
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer())
                )
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new GenericJackson2JsonRedisSerializer(objectMapper)
                        )
                )
                .disableCachingNullValues();
        
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        cacheConfigurations.put("users", 
                defaultConfig.entryTtl(Duration.ofMinutes(30)));
        
        cacheConfigurations.put("userProfiles", 
                defaultConfig.entryTtl(Duration.ofMinutes(15)));
        
        cacheConfigurations.put("conversations", 
                defaultConfig.entryTtl(Duration.ofMinutes(10)));
        
        cacheConfigurations.put("messages", 
                defaultConfig.entryTtl(Duration.ofMinutes(5)));
        
        cacheConfigurations.put("groups", 
                defaultConfig.entryTtl(Duration.ofMinutes(20)));
        
        cacheConfigurations.put("fileMetadata", 
                defaultConfig.entryTtl(Duration.ofHours(1)));
        
        cacheConfigurations.put("presence", 
                defaultConfig.entryTtl(Duration.ofMinutes(2)));
        
        cacheConfigurations.put("onlineUsers", 
                defaultConfig.entryTtl(Duration.ofMinutes(1)));
        
        cacheConfigurations.put("typingIndicators", 
                defaultConfig.entryTtl(Duration.ofSeconds(10)));
        
        cacheConfigurations.put("authTokens", 
                defaultConfig.entryTtl(Duration.ofHours(24)));
        
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .transactionAware()
                .build();
    }
}