package com.chatapp.chat_application.infrastructure.health;

import java.util.Properties;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
@SuppressWarnings("deprecation")
public class RedisHealthIndicator implements HealthIndicator {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    @Override
    public Health health() {
        try {
            RedisConnectionFactory factory = redisTemplate.getConnectionFactory();
            if (factory == null) {
                return Health.down()
                        .withDetail("status", "No connection factory")
                        .build();
            }
            
            RedisConnection connection = factory.getConnection();
            String pong = connection.ping();
            
            if ("PONG".equals(pong)) {
                Properties info = connection.info();
                connection.close();
                
                return Health.up()
                        .withDetail("status", "Connected")
                        .withDetail("version", info.getProperty("redis_version"))
                        .withDetail("mode", info.getProperty("redis_mode"))
                        .withDetail("uptime", info.getProperty("uptime_in_seconds") + " seconds")
                        .withDetail("connectedClients", info.getProperty("connected_clients"))
                        .withDetail("usedMemory", info.getProperty("used_memory_human"))
                        .build();
            } else {
                return Health.down()
                        .withDetail("status", "Ping failed")
                        .build();
            }
            
        } catch (RuntimeException e) {
            log.error("Redis health check failed", e);
            return Health.down()
                    .withDetail("status", "Connection failed")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}