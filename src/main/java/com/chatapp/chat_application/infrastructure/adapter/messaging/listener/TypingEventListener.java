package com.chatapp.chat_application.infrastructure.adapter.messaging.listener;

import java.io.IOException;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.domain.event.UserTypingEvent;
import com.chatapp.chat_application.infrastructure.config.messaging.RabbitMQAdvancedConfiguration;
import com.rabbitmq.client.Channel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class TypingEventListener {
    
    private final SimpMessageSendingOperations messagingTemplate;
    
    @RabbitListener(queues = RabbitMQAdvancedConfiguration.TYPING_QUEUE)
    public void handleTypingIndicator(
            @Payload UserTypingEvent event,
            Message message,
            Channel channel) throws IOException {
        
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        
        log.trace("Processing UserTypingEvent: userId={}, conversationId={}", 
                event.getUserId(), event.getConversationId());
        
        try {
            messagingTemplate.convertAndSend(
                    "/topic/typing/" + event.getConversationId(),
                    event
            );
            
            channel.basicAck(deliveryTag, false);
            
        } catch (IOException | RuntimeException e) {
            log.error("Error processing typing event: {}", event.getEventId(), e);
            channel.basicAck(deliveryTag, false);
        }
    }
}