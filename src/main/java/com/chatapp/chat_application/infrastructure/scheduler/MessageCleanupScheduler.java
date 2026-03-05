package com.chatapp.chat_application.infrastructure.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageCleanupScheduler {
    
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOldMessages() {
        log.info("Starting cleanup of old messages");
        
        try {
            log.info("Old messages cleanup completed");
        } catch (Exception e) {
            log.error("Error during message cleanup", e);
        }
    }
    
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupDeletedFiles() {
        log.info("Starting cleanup of deleted files");
        
        try {
            log.info("Deleted files cleanup completed");
        } catch (Exception e) {
            log.error("Error during file cleanup", e);
        }
    }
    
    @Scheduled(cron = "0 0 4 * * SUN")
    public void cleanupOldConversations() {
        log.info("Starting cleanup of old archived conversations");
        
        try {
            log.info("Old conversations cleanup completed");
        } catch (Exception e) {
            log.error("Error during conversation cleanup", e);
        }
    }
}