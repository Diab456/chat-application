package com.chatapp.chat_application.api;

import com.chatapp.chat_application.api.rest.message.MessageController;
import com.chatapp.chat_application.application.dto.request.message.SendMessageRequest;
import com.chatapp.chat_application.application.dto.response.message.MessageResponse;
import com.chatapp.chat_application.application.usecase.message.SendMessageUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageControllerTest {
    
    @Mock
    private SendMessageUseCase sendMessageUseCase;
    
    @InjectMocks
    private MessageController messageController;
    
    @BeforeEach
    public void setUp() {
    }
    
    @Test
    void testSendMessage() {
        SendMessageRequest request = SendMessageRequest.builder()
                .conversationId("conv123")
                .senderId("user1")
                .content("Hello World")
                .type("TEXT")
                .build();
        
        MessageResponse response = MessageResponse.builder()
                .id("msg123")
                .conversationId("conv123")
                .senderId("user1")
                .content("Hello World")
                .type("TEXT")
                .status("SENT")
                .createdAt(LocalDateTime.now())
                .build();
        
        when(sendMessageUseCase.execute(any(SendMessageRequest.class))).thenReturn(response);
        
        ResponseEntity<?> result = messageController.sendMessage(request);
        
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }
}