package com.chatapp.chat_application.api.websocket;

import com.chatapp.chat_application.application.dto.request.message.SendMessageRequest;
import com.chatapp.chat_application.application.dto.response.message.MessageResponse;
import com.chatapp.chat_application.application.usecase.message.SendMessageUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Objects;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {
    
    private final SendMessageUseCase sendMessageUseCase;
    private final SimpMessagingTemplate messagingTemplate;
    
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload SendMessageRequest request, SimpMessageHeaderAccessor headerAccessor) {
        Principal principal = headerAccessor.getUser();
        
        if (principal != null) {
            log.info("Sending message from user: {}", principal.getName());
            
            MessageResponse response = sendMessageUseCase.execute(request);
            
            messagingTemplate.convertAndSend("/topic/conversation/" + request.getConversationId(), Objects.requireNonNull(response));
            
            if (response.getRecipientId() != null) {
                messagingTemplate.convertAndSendToUser(
                    Objects.requireNonNull(response.getRecipientId()),
                    "/queue/messages",
                    response
                );
            }
        }
    }
    
    @MessageMapping("/chat.private")
    public void sendPrivateMessage(@Payload SendMessageRequest request, SimpMessageHeaderAccessor headerAccessor) {
        Principal principal = headerAccessor.getUser();
        
        if (principal != null) {
            log.info("Sending private message from user: {}", principal.getName());
            
            MessageResponse response = sendMessageUseCase.execute(request);
            
            if (response.getRecipientId() != null) {
                messagingTemplate.convertAndSendToUser(
                    Objects.requireNonNull(response.getRecipientId()),
                    "/queue/messages",
                    response
                );
            }
            
            messagingTemplate.convertAndSendToUser(
                Objects.requireNonNull(response.getSenderId()),
                "/queue/messages",
                response
            );
        }
    }
}