package com.chatapp.chat_application.infrastructure.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketHealthIndicator implements HealthIndicator {
    
    private final SimpUserRegistry simpUserRegistry;
    
    @Override
    public Health health() {
        try {
            int activeUsers = simpUserRegistry.getUserCount();
            int activeSessions = simpUserRegistry.getUsers().stream()
                    .mapToInt(user -> user.getSessions().size())
                    .sum();
            
            return Health.up()
                    .withDetail("status", "WebSocket broker operational")
                    .withDetail("activeUsers", activeUsers)
                    .withDetail("activeSessions", activeSessions)
                    .build();
            
        } catch (Exception e) {
            log.error("WebSocket health check failed", e);
            return Health.down()
                    .withDetail("status", "WebSocket broker down")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}