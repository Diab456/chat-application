package com.chatapp.chat_application.infrastructure.adapter.messaging.listener;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.infrastructure.config.messaging.RabbitMQAdvancedConfiguration;
import com.chatapp.chat_application.shared.metrics.CustomMetrics;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeadLetterQueueListener {
    
    private final CustomMetrics customMetrics;
    
    @RabbitListener(queues = RabbitMQAdvancedConfiguration.MESSAGE_DLQ)
    public void handleMessageDLQ(Message message) {
        logDLQ("MESSAGE_DLQ", message);
        customMetrics.recordError("message_dlq");
    }
    
    @RabbitListener(queues = RabbitMQAdvancedConfiguration.PRESENCE_DLQ)
    public void handlePresenceDLQ(Message message) {
        logDLQ("PRESENCE_DLQ", message);
        customMetrics.recordError("presence_dlq");
    }
    
    @RabbitListener(queues = RabbitMQAdvancedConfiguration.TYPING_DLQ)
    public void handleTypingDLQ(Message message) {
        logDLQ("TYPING_DLQ", message);
        customMetrics.recordError("typing_dlq");
    }
    
    @RabbitListener(queues = RabbitMQAdvancedConfiguration.NOTIFICATION_DLQ)
    public void handleNotificationDLQ(Message message) {
        logDLQ("NOTIFICATION_DLQ", message);
        customMetrics.recordError("notification_dlq");
    }
    
    private void logDLQ(String queueName, Message message) {
        String messageId = message.getMessageProperties().getMessageId();
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        Map<String, Object> headers = message.getMessageProperties().getHeaders();
        
        log.error("Message sent to DLQ: queue={}, messageId={}, body={}, headers={}", 
                queueName, messageId, body, headers);
    }
}