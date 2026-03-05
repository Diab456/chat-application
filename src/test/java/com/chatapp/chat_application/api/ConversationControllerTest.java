package com.chatapp.chat_application.api;

import com.chatapp.chat_application.api.rest.conversation.ConversationController;
import com.chatapp.chat_application.application.dto.request.conversation.CreateConversationRequest;
import com.chatapp.chat_application.application.dto.response.conversation.ConversationResponse;
import com.chatapp.chat_application.application.usecase.conversation.CreateConversationUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConversationControllerTest {
    
    @Mock
    private CreateConversationUseCase createConversationUseCase;
    
    @InjectMocks
    private ConversationController conversationController;
    
    @BeforeEach
    public void setUp() {
    }
    
    @Test
    void testCreateConversation() {
        CreateConversationRequest request = CreateConversationRequest.builder()
                .userId1("user1")
                .userId2("user2")
                .build();
        
        ConversationResponse response = ConversationResponse.builder()
                .id("conv123")
                .type("PRIVATE")
                .participants(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();
        
        when(createConversationUseCase.execute(any(CreateConversationRequest.class))).thenReturn(response);
        
        ResponseEntity<?> result = conversationController.createConversation(request);
        
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }
}