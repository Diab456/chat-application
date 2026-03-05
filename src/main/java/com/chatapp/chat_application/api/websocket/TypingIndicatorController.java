package com.chatapp.chat_application.api.websocket;

import com.chatapp.chat_application.application.port.out.CacheServicePort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.domain.event.UserTypingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
public class TypingIndicatorController {
    
    private final CacheServicePort cacheService;
    private final MessageQueuePort messageQueue;
    private final SimpMessagingTemplate messagingTemplate;
    
    @MessageMapping("/typing.start")
    public void startTyping(@Payload Map<String, String> payload, SimpMessageHeaderAccessor headerAccessor) {
        Principal principal = headerAccessor.getUser();
        
        if (principal != null) {
            String userId = principal.getName();
            String conversationId = payload.get("conversationId");
            
            log.debug("User {} started typing in conversation {}", userId, conversationId);
            
            cacheService.set("typing:" + conversationId + ":" + userId, "true", 10L);
            
            UserTypingEvent event = UserTypingEvent.startTyping(userId, conversationId);
            messageQueue.publishTypingEvent(event);
            
            Map<String, Object> typingUpdate = new HashMap<>();
            typingUpdate.put("userId", userId);
            typingUpdate.put("conversationId", conversationId);
            typingUpdate.put("isTyping", true);
            typingUpdate.put("timestamp", LocalDateTime.now());
            
            messagingTemplate.convertAndSend("/topic/conversation/" + conversationId + "/typing", typingUpdate);
        }
    }
    
    @MessageMapping("/typing.stop")
    public void stopTyping(@Payload Map<String, String> payload, SimpMessageHeaderAccessor headerAccessor) {
        Principal principal = headerAccessor.getUser();
        
        if (principal != null) {
            String userId = principal.getName();
            String conversationId = payload.get("conversationId");
            
            log.debug("User {} stopped typing in conversation {}", userId, conversationId);
            
            cacheService.delete("typing:" + conversationId + ":" + userId);
            
            UserTypingEvent event = UserTypingEvent.stopTyping(userId, conversationId);
            messageQueue.publishTypingEvent(event);
            
            Map<String, Object> typingUpdate = new HashMap<>();
            typingUpdate.put("userId", userId);
            typingUpdate.put("conversationId", conversationId);
            typingUpdate.put("isTyping", false);
            typingUpdate.put("timestamp", LocalDateTime.now());
            
            messagingTemplate.convertAndSend("/topic/conversation/" + conversationId + "/typing", typingUpdate);
        }
    }
}