package com.chatapp.chat_application.infrastructure.health;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQHealthIndicator implements HealthIndicator {
    
    private final RabbitTemplate rabbitTemplate;
    
    @Override
    public Health health() {
        try {
            // Check connection
            var connectionFactory = rabbitTemplate.getConnectionFactory();
            var connection = connectionFactory.createConnection();
            
            if (connection.isOpen()) {
                connection.close();
                
                return Health.up()
                        .withDetail("status", "Connected")
                        .withDetail("host", connectionFactory.getHost())
                        .withDetail("port", connectionFactory.getPort())
                        .withDetail("virtualHost", connectionFactory.getVirtualHost())
                        .build();
            } else {
                return Health.down()
                        .withDetail("status", "Connection closed")
                        .build();
            }
            
        } catch (Exception e) {
            log.error("RabbitMQ health check failed", e);
            return Health.down()
                    .withDetail("status", "Connection failed")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}