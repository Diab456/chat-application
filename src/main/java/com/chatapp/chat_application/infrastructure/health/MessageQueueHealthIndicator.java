package com.chatapp.chat_application.infrastructure.health;

import java.util.HashMap;
import java.util.Map;

import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.infrastructure.config.messaging.RabbitMQAdvancedConfiguration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageQueueHealthIndicator implements HealthIndicator {
    
    private final AmqpAdmin amqpAdmin;
    
    @Override
    public Health health() {
        try {
            Map<String, Object> queueDetails = new HashMap<>();
            
            // Check main queues
            addQueueInfo(queueDetails, "messageQueue", 
                    RabbitMQAdvancedConfiguration.MESSAGE_QUEUE);
            addQueueInfo(queueDetails, "presenceQueue", 
                    RabbitMQAdvancedConfiguration.PRESENCE_QUEUE);
            addQueueInfo(queueDetails, "typingQueue", 
                    RabbitMQAdvancedConfiguration.TYPING_QUEUE);
            addQueueInfo(queueDetails, "notificationQueue", 
                    RabbitMQAdvancedConfiguration.NOTIFICATION_QUEUE);
            
            // Check DLQs
            addQueueInfo(queueDetails, "messageDLQ", 
                    RabbitMQAdvancedConfiguration.MESSAGE_DLQ);
            addQueueInfo(queueDetails, "presenceDLQ", 
                    RabbitMQAdvancedConfiguration.PRESENCE_DLQ);
            
            // Check for messages in DLQ (warning if > 0)
            QueueInformation messageDlqInfo = amqpAdmin.getQueueInfo(
                    RabbitMQAdvancedConfiguration.MESSAGE_DLQ);
            
            if (messageDlqInfo != null && messageDlqInfo.getMessageCount() > 0) {
                return Health.up()
                        .withDetail("status", "UP with warnings")
                        .withDetail("warning", "Messages in DLQ")
                        .withDetail("messageDLQCount", messageDlqInfo.getMessageCount())
                        .withDetails(queueDetails)
                        .build();
            }
            
            return Health.up()
                    .withDetail("status", "All queues operational")
                    .withDetails(queueDetails)
                    .build();
            
        } catch (Exception e) {
            log.error("Message queue health check failed", e);
            return Health.down()
                    .withDetail("status", "Queue check failed")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
    
    private void addQueueInfo(Map<String, Object> details, String key, String queueName) {
        try {
            QueueInformation info = amqpAdmin.getQueueInfo(queueName);
            if (info != null) {
                Map<String, Object> queueInfo = new HashMap<>();
                queueInfo.put("messageCount", info.getMessageCount());
                queueInfo.put("consumerCount", info.getConsumerCount());
                details.put(key, queueInfo);
            } else {
                details.put(key, "Queue not found");
            }
        } catch (Exception e) {
            details.put(key, "Error: " + e.getMessage());
        }
    }
}