package com.chatapp.chat_application.infrastructure.adapter.notification;

import org.springframework.stereotype.Component;

import com.chatapp.chat_application.application.port.out.NotificationServicePort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationServiceAdapter implements NotificationServicePort {
    
    @Override
    public void sendPushNotification(String userId, String title, String body) {
        if (userId == null || title == null || body == null) {
            log.warn("Cannot send push notification with null parameters");
            return;
        }
        log.info("Sending push notification to user: {}, title: {}", userId, title);
    }
    
    @Override
    public void sendEmailNotification(String email, String subject, String body) {
        if (email == null || subject == null || body == null) {
            log.warn("Cannot send email notification with null parameters");
            return;
        }
        log.info("Sending email notification to: {}, subject: {}", email, subject);
    }
    
    @Override
    public void sendSmsNotification(String phoneNumber, String message) {
        if (phoneNumber == null || message == null) {
            log.warn("Cannot send SMS notification with null parameters");
            return;
        }
        log.info("Sending SMS notification to: {}", phoneNumber);
    }
}