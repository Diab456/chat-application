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

import com.chatapp.chat_application.domain.event.UserPresenceEvent;
import com.chatapp.chat_application.infrastructure.config.messaging.RabbitMQAdvancedConfiguration;
import com.chatapp.chat_application.shared.metrics.CustomMetrics;
import com.rabbitmq.client.Channel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
@SuppressWarnings({"null", "NullableProblems"})
public class PresenceEventListener {
    
    private final RedisTemplate<String, String> redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final SimpMessageSendingOperations messagingTemplate;
    private final CustomMetrics customMetrics;
    
    private static final int MAX_RETRY_COUNT = 3;
    private static final String IDEMPOTENCY_PREFIX = "idempotency:presence:";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofDays(7);
    
    @RabbitListener(queues = RabbitMQAdvancedConfiguration.PRESENCE_QUEUE)
    public void handlePresenceUpdate(
            @Payload UserPresenceEvent event,
            @Header(value = "x-retry-count", defaultValue = "0") int retryCount,
            Message message,
            Channel channel) throws IOException {
        
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        String eventId = event.getEventId();
        
        log.debug("Processing UserPresenceEvent: eventId={}, userId={}", eventId, event.getUserId());
        
        try {
            if (!checkAndMarkProcessed(eventId)) {
                log.debug("Duplicate presence event, acknowledging: {}", eventId);
                channel.basicAck(deliveryTag, false);
                return;
            }
            
            processPresenceUpdate(event);
            channel.basicAck(deliveryTag, false);
            
            log.debug("UserPresenceEvent processed successfully: {}", eventId);
            
        } catch (IOException e) {
            log.error("IO error processing UserPresenceEvent: eventId={}", eventId, e);
            handleFailure(event, retryCount, deliveryTag, channel);
        } catch (Exception e) {
            log.error("Error processing UserPresenceEvent: eventId={}", eventId, e);
            handleFailure(event, retryCount, deliveryTag, channel);
        }
    }
    
    private void processPresenceUpdate(UserPresenceEvent event) {
        messagingTemplate.convertAndSend("/topic/presence", event);
        
        log.debug("Presence update sent via WebSocket: userId={}, status={}", 
                event.getUserId(), event.getCurrentStatus());
    }
    
    private void handleFailure(
            UserPresenceEvent event,
            int retryCount,
            long deliveryTag,
            Channel channel) throws IOException {
        
        if (retryCount < MAX_RETRY_COUNT) {
            log.warn("Retrying presence event: eventId={}, attempt={}/{}", 
                    event.getEventId(), retryCount + 1, MAX_RETRY_COUNT);
            
            sendToRetryQueue(event, retryCount + 1);
            channel.basicAck(deliveryTag, false);
            customMetrics.recordError("presence_retry");
            
        } else {
            log.error("Max retries exceeded for presence event: {}", event.getEventId());
            customMetrics.recordError("presence_max_retries_exceeded");
            channel.basicReject(deliveryTag, false);
        }
    }
    
    private void sendToRetryQueue(UserPresenceEvent event, int newRetryCount) {
        rabbitTemplate.convertAndSend(
                RabbitMQAdvancedConfiguration.RETRY_EXCHANGE,
                "presence.retry",
                event,
                msg -> {
                    msg.getMessageProperties().setHeader("x-retry-count", newRetryCount);
                    msg.getMessageProperties().setHeader("x-original-queue", 
                            RabbitMQAdvancedConfiguration.PRESENCE_QUEUE);
                    return msg;
                }
        );
    }
    
    private boolean checkAndMarkProcessed(String eventId) {
        if (eventId == null || eventId.isEmpty()) {
            return false;
        }
        
        String key = IDEMPOTENCY_PREFIX + eventId;
        Boolean wasAbsent = redisTemplate.opsForValue().setIfAbsent(
            key, 
            String.valueOf(System.currentTimeMillis()), 
            IDEMPOTENCY_TTL
        );
        
        if (Boolean.TRUE.equals(wasAbsent)) {
            log.debug("Presence event processed for first time: {}", eventId);
            return true;
        } else {
            log.warn("Duplicate presence event detected: {}", eventId);
            return false;
        }
    }
}