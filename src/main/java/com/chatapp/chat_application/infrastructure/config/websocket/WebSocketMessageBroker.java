package com.chatapp.chat_application.infrastructure.config.websocket;

import org.springframework.lang.NonNull;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketMessageBroker {
    
    private final SimpMessageSendingOperations messagingTemplate;
    
    public void sendToUser(@NonNull String userId, @NonNull String destination, @NonNull Object payload) {
        messagingTemplate.convertAndSendToUser(userId, destination, payload);
        log.debug("Message sent to user: userId={}, destination={}", userId, destination);
    }
    
    public void sendToTopic(@NonNull String destination, @NonNull Object payload) {
        messagingTemplate.convertAndSend("/topic" + destination, payload);
        log.debug("Message sent to topic: destination={}", destination);
    }
    
    public void sendToQueue(@NonNull String destination, @NonNull Object payload) {
        messagingTemplate.convertAndSend("/queue" + destination, payload);
        log.debug("Message sent to queue: destination={}", destination);
    }
    
    public void broadcastMessage(@NonNull Object payload) {
        messagingTemplate.convertAndSend("/topic/public", payload);
        log.debug("Broadcast message sent");
    }
}