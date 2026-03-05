package com.chatapp.chat_application.infrastructure.adapter.messaging;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.domain.event.MessageReadEvent;
import com.chatapp.chat_application.domain.event.MessageSentEvent;
import com.chatapp.chat_application.domain.event.UserPresenceEvent;
import com.chatapp.chat_application.domain.event.UserTypingEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageQueueAdapter implements MessageQueuePort {
    
    private final RabbitMQMessagePublisher publisher;
    
    @Override
    public void publishMessageEvent(MessageSentEvent event) {
        publisher.publishMessageSentEvent(event);
    }
    
    @Override
    public void publishMessageReadEvent(MessageReadEvent event) {
        publisher.publishMessageReadEvent(event);
    }
    
    @Override
    public void publishPresenceEvent(UserPresenceEvent event) {
        publisher.publishPresenceEvent(event);
    }
    
    @Override
    public void publishTypingEvent(UserTypingEvent event) {
        publisher.publishTypingEvent(event);
    }
    
    @Override
    public void sendToUser(String userId, Object message) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("userId", userId);
        notification.put("payload", message);
        notification.put("timestamp", System.currentTimeMillis());
        
        publisher.sendNotificationToUser(userId, notification);
    }
    
    @Override
    public void sendReadReceiptToUser(String userId, String messageId) {
        Map<String, Object> receipt = new HashMap<>();
        receipt.put("type", "READ_RECEIPT");
        receipt.put("messageId", messageId);
        receipt.put("timestamp", System.currentTimeMillis());
        
        publisher.sendNotificationToUser(userId, receipt);
    }
    
    @Override
    public void notifyMessageDeletion(String conversationId, Map<String, Object> notification) {
        notification.put("type", "MESSAGE_DELETED");
        notification.put("conversationId", conversationId);
        
        publisher.publishToQueue(
            "chat.exchange",
            "notification.message.deleted",
            notification
        );
    }
    
    @Override
    public void notifyMessageUpdate(String conversationId, Map<String, Object> notification) {
        notification.put("type", "MESSAGE_UPDATED");
        notification.put("conversationId", conversationId);
        
        publisher.publishToQueue(
            "chat.exchange",
            "notification.message.updated",
            notification
        );
    }
    
    @Override
    public void notifyFileDeleted(String conversationId, Map<String, Object> notification) {
        notification.put("type", "FILE_DELETED");
        notification.put("conversationId", conversationId);
        
        publisher.publishToQueue(
            "chat.exchange",
            "notification.file.deleted",
            notification
        );
    }
}