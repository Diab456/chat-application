package com.chatapp.chat_application.infrastructure.adapter.messaging;

import java.util.Map;
import java.util.UUID;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.domain.event.MessageReadEvent;
import com.chatapp.chat_application.domain.event.MessageSentEvent;
import com.chatapp.chat_application.domain.event.UserPresenceEvent;
import com.chatapp.chat_application.domain.event.UserTypingEvent;
import com.chatapp.chat_application.infrastructure.config.messaging.RabbitMQAdvancedConfiguration;
import com.chatapp.chat_application.shared.metrics.CustomMetrics;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQMessagePublisher {

    private final RabbitTemplate rabbitTemplate;
    private final CustomMetrics customMetrics;

    public void publishMessageSentEvent(MessageSentEvent event) {
        String correlationId = UUID.randomUUID().toString();

        log.debug("Publishing MessageSentEvent: messageId={}, conversationId={}",
                event.getMessageId(), event.getConversationId());

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQAdvancedConfiguration.CHAT_EXCHANGE,
                    "message.sent",
                    event,
                    message -> {
                        message.getMessageProperties().setMessageId(correlationId);
                        message.getMessageProperties().setContentType("application/json");
                        message.getMessageProperties().setPriority(5);
                        message.getMessageProperties().setHeader("event-type", "MESSAGE_SENT");
                        message.getMessageProperties().setHeader("message-id", event.getMessageId());
                        return message;
                    }
            );

            customMetrics.recordMessageSent(event.getMessageType());
            log.debug("MessageSentEvent published successfully: correlationId={}", correlationId);

        } catch (AmqpException | IllegalStateException e) {
            log.error("Failed to publish MessageSentEvent: messageId={}", event.getMessageId(), e);
            customMetrics.recordError("message_publish_failed");
            throw e;
        }
    }

    public void publishMessageReadEvent(MessageReadEvent event) {
        String correlationId = UUID.randomUUID().toString();

        log.debug("Publishing MessageReadEvent: messageId={}", event.getMessageId());

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQAdvancedConfiguration.CHAT_EXCHANGE,
                    "message.read",
                    event,
                    message -> {
                        message.getMessageProperties().setMessageId(correlationId);
                        message.getMessageProperties().setContentType("application/json");
                        message.getMessageProperties().setPriority(3);
                        message.getMessageProperties().setHeader("event-type", "MESSAGE_READ");
                        return message;
                    }
            );

            customMetrics.recordMessageRead();
            log.debug("MessageReadEvent published successfully: correlationId={}", correlationId);

        } catch (AmqpException | IllegalStateException e) {
            log.error("Failed to publish MessageReadEvent: messageId={}", event.getMessageId(), e);
            customMetrics.recordError("message_read_publish_failed");
            throw e;
        }
    }

    public void publishPresenceEvent(UserPresenceEvent event) {
        String correlationId = UUID.randomUUID().toString();

        log.debug("Publishing UserPresenceEvent: userId={}, status={}",
                event.getUserId(), event.getCurrentStatus());

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQAdvancedConfiguration.CHAT_EXCHANGE,
                    "presence.updated",
                    event,
                    message -> {
                        message.getMessageProperties().setMessageId(correlationId);
                        message.getMessageProperties().setContentType("application/json");
                        message.getMessageProperties().setPriority(2);
                        message.getMessageProperties().setHeader("event-type", "PRESENCE_UPDATED");
                        message.getMessageProperties().setHeader("user-id", event.getUserId());
                        return message;
                    }
            );

            log.debug("UserPresenceEvent published successfully: correlationId={}", correlationId);

        } catch (AmqpException | IllegalStateException e) {
            log.error("Failed to publish UserPresenceEvent: userId={}", event.getUserId(), e);
            customMetrics.recordError("presence_publish_failed");
            throw e;
        }
    }

    public void publishTypingEvent(UserTypingEvent event) {
        String correlationId = UUID.randomUUID().toString();

        log.debug("Publishing UserTypingEvent: userId={}, conversationId={}",
                event.getUserId(), event.getConversationId());

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQAdvancedConfiguration.CHAT_EXCHANGE,
                    "typing.indicator",
                    event,
                    message -> {
                        message.getMessageProperties().setMessageId(correlationId);
                        message.getMessageProperties().setContentType("application/json");
                        message.getMessageProperties().setPriority(1);
                        message.getMessageProperties().setHeader("event-type", "TYPING_INDICATOR");
                        message.getMessageProperties().setExpiration("5000");
                        return message;
                    }
            );

            log.debug("UserTypingEvent published successfully: correlationId={}", correlationId);

        } catch (AmqpException | IllegalStateException e) {
            log.error("Failed to publish UserTypingEvent: userId={}", event.getUserId(), e);
            customMetrics.recordError("typing_publish_failed");
        }
    }

    public void sendNotificationToUser(String userId, Map<String, Object> notification) {
        String correlationId = UUID.randomUUID().toString();

        log.debug("Sending notification to user: userId={}", userId);

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQAdvancedConfiguration.CHAT_EXCHANGE,
                    "notification.user",
                    notification,
                    message -> {
                        message.getMessageProperties().setMessageId(correlationId);
                        message.getMessageProperties().setContentType("application/json");
                        message.getMessageProperties().setPriority(4);
                        message.getMessageProperties().setHeader("event-type", "USER_NOTIFICATION");
                        message.getMessageProperties().setHeader("user-id", userId);
                        return message;
                    }
            );

            log.debug("Notification sent successfully: correlationId={}, userId={}", correlationId, userId);

        } catch (AmqpException | IllegalStateException e) {
            log.error("Failed to send notification to user: userId={}", userId, e);
            customMetrics.recordError("notification_send_failed");
            throw e;
        }
    }

    public void publishToQueue(String exchange, String routingKey, Object payload) {
        String correlationId = UUID.randomUUID().toString();

        log.debug("Publishing to custom queue: exchange={}, routingKey={}", exchange, routingKey);

        try {
            rabbitTemplate.convertAndSend(
                    exchange,
                    routingKey,
                    payload,
                    message -> {
                        message.getMessageProperties().setMessageId(correlationId);
                        message.getMessageProperties().setContentType("application/json");
                        return message;
                    }
            );

            log.debug("Published to queue successfully: correlationId={}", correlationId);

        } catch (AmqpException | IllegalStateException e) {
            log.error("Failed to publish to queue: exchange={}, routingKey={}", exchange, routingKey, e);
            customMetrics.recordError("custom_queue_publish_failed");
            throw e;
        }
    }
}