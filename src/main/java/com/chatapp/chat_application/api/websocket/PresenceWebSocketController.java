package com.chatapp.chat_application.api.websocket;

import com.chatapp.chat_application.application.port.out.CacheServicePort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.domain.event.UserPresenceEvent;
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
public class PresenceWebSocketController {
    
    private final CacheServicePort cacheService;
    private final MessageQueuePort messageQueue;
    private final SimpMessagingTemplate messagingTemplate;
    
    @MessageMapping("/presence.update")
    public void updatePresence(@Payload Map<String, String> payload, SimpMessageHeaderAccessor headerAccessor) {
        Principal principal = headerAccessor.getUser();
        
        if (principal != null) {
            String userId = principal.getName();
            String status = payload.get("status");
            
            log.info("Updating presence for user: {} to status: {}", userId, status);
            
            cacheService.set("presence:" + userId, status, 3600L);
            
            UserPresenceEvent event = UserPresenceEvent.create(
                userId,
                status,
                headerAccessor.getSessionId(),
                LocalDateTime.now().toString()
            );
            
            messageQueue.publishPresenceEvent(event);
            
            Map<String, Object> presenceUpdate = new HashMap<>();
            presenceUpdate.put("userId", userId);
            presenceUpdate.put("status", status);
            presenceUpdate.put("timestamp", LocalDateTime.now());
            
            messagingTemplate.convertAndSend("/topic/presence", presenceUpdate);
        }
    }
    
    @MessageMapping("/presence.heartbeat")
    public void heartbeat(SimpMessageHeaderAccessor headerAccessor) {
        Principal principal = headerAccessor.getUser();
        
        if (principal != null) {
            String userId = principal.getName();
            
            cacheService.set("heartbeat:" + userId, String.valueOf(System.currentTimeMillis()), 60L);
            
            log.debug("Heartbeat received from user: {}", userId);
        }
    }
}