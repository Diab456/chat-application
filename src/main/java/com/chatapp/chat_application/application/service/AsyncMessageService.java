package com.chatapp.chat_application.application.service;

import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.NotificationServicePort;
import com.chatapp.chat_application.domain.event.MessageSentEvent;
import com.chatapp.chat_application.domain.model.message.Message;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class AsyncMessageService {
    
    private final MessageQueuePort messageQueue;
    private final NotificationServicePort notificationService;
    
    @Async("messageProcessingExecutor")
    @Timed(value = "message.async.process", description = "Time to async process message")
    public CompletableFuture<Void> processMessageAsync(Message message) {
        log.debug("Processing message asynchronously: {}", message.getId());
        
        try {
            // Publish to message queue
            MessageSentEvent event = MessageSentEvent.create(
                    message.getId(),
                    message.getConversationId(),
                    message.getSenderId(),
                    message.getRecipientId(),
                    message.getContent(),
                    message.getType().name()
            );
            
            messageQueue.publishMessageEvent(event);
            
            log.debug("Message processed successfully: {}", message.getId());
            
            return CompletableFuture.completedFuture(null);
            
        } catch (Exception e) {
            log.error("Error processing message asynchronously: {}", message.getId(), e);
            return CompletableFuture.failedFuture(e);
        }
    }
    
    @Async("notificationExecutor")
    @Timed(value = "notification.async.send", description = "Time to async send notification")
    public CompletableFuture<Void> sendNotificationAsync(String userId, String title, String body) {
        log.debug("Sending notification asynchronously to user: {}", userId);
        
        try {
            notificationService.sendPushNotification(userId, title, body);
            
            log.debug("Notification sent successfully to user: {}", userId);
            
            return CompletableFuture.completedFuture(null);
            
        } catch (Exception e) {
            log.error("Error sending notification asynchronously to user: {}", userId, e);
            return CompletableFuture.failedFuture(e);
        }
    }
}