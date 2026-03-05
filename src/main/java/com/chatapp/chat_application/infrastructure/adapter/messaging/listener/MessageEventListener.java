package com.chatapp.chat_application.infrastructure.adapter.messaging.listener;

import java.io.IOException;
import java.time.Duration;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.domain.event.MessageSentEvent;
import com.chatapp.chat_application.infrastructure.config.messaging.RabbitMQAdvancedConfiguration;
import com.chatapp.chat_application.shared.metrics.CustomMetrics;
import com.rabbitmq.client.Channel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
@SuppressWarnings({"null", "NullableProblems"})
public class MessageEventListener {
    
    private final RedisTemplate<String, String> redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final SimpMessageSendingOperations messagingTemplate;
    private final CustomMetrics customMetrics;
    
    private static final int MAX_RETRY_COUNT = 3;
    private static final String IDEMPOTENCY_PREFIX = "idempotency:message:";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofDays(7);
    
    @RabbitListener(queues = RabbitMQAdvancedConfiguration.MESSAGE_QUEUE)
    public void handleMessageSent(
            @Payload MessageSentEvent event,
            @Header(value = "x-retry-count", defaultValue = "0") int retryCount,
            Message message,
            Channel channel) throws IOException {
        
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        String messageId = event.getMessageId();
        
        log.info("Processing MessageSentEvent: messageId={}, retryCount={}", messageId, retryCount);
        
        try {
            if (!checkAndMarkProcessed(messageId)) {
                log.warn("Duplicate message detected, acknowledging: {}", messageId);
                channel.basicAck(deliveryTag, false);
                return;
            }
            
            processMessageSent(event);
            channel.basicAck(deliveryTag, false);
            customMetrics.recordMessageDelivered();
            
            log.info("MessageSentEvent processed successfully: {}", messageId);
            
        } catch (IOException e) {
            log.error("IO error processing MessageSentEvent: messageId={}, retryCount={}", 
                    messageId, retryCount, e);
            handleFailure(event, retryCount, deliveryTag, channel);
        } catch (Exception e) {
            log.error("Error processing MessageSentEvent: messageId={}, retryCount={}", 
                    messageId, retryCount, e);
            handleFailure(event, retryCount, deliveryTag, channel);
        }
    }
    
    private void processMessageSent(MessageSentEvent event) {
        if (event.getRecipientId() != null && !event.getRecipientId().isEmpty()) {
            messagingTemplate.convertAndSendToUser(
                    event.getRecipientId(),
                    "/queue/messages",
                    event
            );
        }
        
        messagingTemplate.convertAndSend(
                "/topic/conversation/" + event.getConversationId(),
                event
        );
        
        log.debug("Message sent via WebSocket: conversationId={}", event.getConversationId());
    }
    
    private void handleFailure(
            MessageSentEvent event,
            int retryCount,
            long deliveryTag,
            Channel channel) throws IOException {
        
        if (retryCount < MAX_RETRY_COUNT) {
            log.warn("Retrying message: messageId={}, attempt={}/{}", 
                    event.getMessageId(), retryCount + 1, MAX_RETRY_COUNT);
            
            sendToRetryQueue(event, retryCount + 1);
            channel.basicAck(deliveryTag, false);
            customMetrics.recordError("message_retry");
            
        } else {
            log.error("Max retries exceeded: messageId={}, sending to DLQ", event.getMessageId());
            customMetrics.recordError("message_max_retries_exceeded");
            channel.basicReject(deliveryTag, false);
        }
    }
    
    private void sendToRetryQueue(MessageSentEvent event, int newRetryCount) {
        rabbitTemplate.convertAndSend(
                RabbitMQAdvancedConfiguration.RETRY_EXCHANGE,
                "message.retry",
                event,
                msg -> {
                    msg.getMessageProperties().setHeader("x-retry-count", newRetryCount);
                    msg.getMessageProperties().setHeader("x-original-queue", 
                            RabbitMQAdvancedConfiguration.MESSAGE_QUEUE);
                    return msg;
                }
        );
    }
    
    private boolean checkAndMarkProcessed(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            return false;
        }
        
        String key = IDEMPOTENCY_PREFIX + messageId;
        Boolean wasAbsent = redisTemplate.opsForValue().setIfAbsent(
            key, 
            String.valueOf(System.currentTimeMillis()), 
            IDEMPOTENCY_TTL
        );
        
        if (Boolean.TRUE.equals(wasAbsent)) {
            log.debug("Message processed for first time: {}", messageId);
            return true;
        } else {
            log.warn("Duplicate message detected (atomic check): {}", messageId);
            return false;
        }
    }
}