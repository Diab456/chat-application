package com.chatapp.chat_application.infrastructure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.chatapp.chat_application.domain.event.MessageSentEvent;
import com.chatapp.chat_application.domain.event.UserPresenceEvent;
import com.chatapp.chat_application.infrastructure.adapter.messaging.RabbitMQMessagePublisher;
import com.chatapp.chat_application.shared.metrics.CustomMetrics;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("unused")
class RabbitMQMessagePublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private CustomMetrics customMetrics;

    @InjectMocks
    private RabbitMQMessagePublisher publisher;

    @Test
    void testPublishMessageSentEvent() {
        MessageSentEvent event = MessageSentEvent.create(
                "msg123", "conv123", "user1", "user2", "Hello", "TEXT"
        );

        publisher.publishMessageSentEvent(event);

        verify(rabbitTemplate).convertAndSend(
                eq("chat.exchange"),
                eq("message.sent"),
                eq(event),
                any(MessagePostProcessor.class)
        );
    }

    @Test
    void testPublishPresenceEvent() {
        UserPresenceEvent event = UserPresenceEvent.create(
                "user123", "OFFLINE", "ONLINE", "session123"
        );

        publisher.publishPresenceEvent(event);

        verify(rabbitTemplate).convertAndSend(
                eq("chat.exchange"),
                eq("presence.updated"),
                eq(event),
                any(MessagePostProcessor.class)
        );
    }

    @Test
    void testPublishToQueue() {
        String exchange = "chat.exchange";
        String routingKey = "test.key";
        Object payload = new Object();

        publisher.publishToQueue(exchange, routingKey, payload);

        verify(rabbitTemplate).convertAndSend(
                eq(exchange),
                eq(routingKey),
                eq(payload),
                any(MessagePostProcessor.class)
        );
    }
}