package com.chatapp.chat_application.application;

import com.chatapp.chat_application.application.dto.request.message.SendMessageRequest;
import com.chatapp.chat_application.application.dto.response.message.MessageResponse;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.application.usecase.message.SendMessageUseCase;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.ConversationType;
import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.model.message.MessageStatus;
import com.chatapp.chat_application.domain.model.message.MessageType;
import com.chatapp.chat_application.domain.service.MessageDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SendMessageUseCaseTest {
    
    @Mock
    private MessageRepositoryPort messageRepository;
    
    @Mock
    private ConversationRepositoryPort conversationRepository;
    
    @Mock
    private UserRepositoryPort userRepository;
    
    @Mock
    private MessageQueuePort messageQueue;
    
    @Mock
    private MessageDomainService messageDomainService;
    
    private SendMessageUseCase sendMessageUseCase;
    
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        sendMessageUseCase = new SendMessageUseCase(
            messageRepository, 
            conversationRepository, 
            userRepository,
            messageQueue,
            messageDomainService
        );
    }
    
    @Test
    void testExecute_Success() {
        SendMessageRequest request = SendMessageRequest.builder()
                .conversationId("conv123")
                .senderId("user1")
                .content("Hello World")
                .type("TEXT")
                .build();
        
        Conversation conversation = Conversation.builder()
                .id("conv123")
                .type(ConversationType.PRIVATE)
                .participants(Arrays.asList("user1", "user2"))
                .build();
        
        Message savedMessage = Message.builder()
                .id("msg123")
                .conversationId("conv123")
                .senderId("user1")
                .content("Hello World")
                .type(MessageType.TEXT)
                .status(MessageStatus.SENT)
                .createdAt(LocalDateTime.now())
                .build();
        
        when(conversationRepository.findById("conv123")).thenReturn(Optional.of(conversation));
        when(messageRepository.save(any(Message.class))).thenReturn(savedMessage);
        
        MessageResponse response = sendMessageUseCase.execute(request);
        
        assertNotNull(response);
        assertEquals("msg123", response.getId());
        assertEquals("Hello World", response.getContent());
        assertEquals("TEXT", response.getType());
        
        verify(conversationRepository).findById("conv123");
        verify(messageRepository).save(any(Message.class));
    }
    
    @Test
    void testExecute_ConversationNotFound() {
        SendMessageRequest request = SendMessageRequest.builder()
                .conversationId("conv123")
                .senderId("user1")
                .content("Hello World")
                .type("TEXT")
                .build();
        
        when(conversationRepository.findById("conv123")).thenReturn(Optional.empty());
        
        Exception exception = assertThrows(RuntimeException.class, () -> sendMessageUseCase.execute(request));
        assertNotNull(exception);
        
        verify(conversationRepository).findById("conv123");
        verify(messageRepository, never()).save(any());
    }
    
    @Test
    void testExecute_UserNotInConversation() {
        SendMessageRequest request = SendMessageRequest.builder()
                .conversationId("conv123")
                .senderId("user3")
                .content("Hello World")
                .type("TEXT")
                .build();
        
        Conversation conversation = Conversation.builder()
                .id("conv123")
                .type(ConversationType.PRIVATE)
                .participants(Arrays.asList("user1", "user2"))
                .build();
        
        when(conversationRepository.findById("conv123")).thenReturn(Optional.of(conversation));
        
        Exception exception = assertThrows(RuntimeException.class, () -> sendMessageUseCase.execute(request));
        assertNotNull(exception);
        
        verify(conversationRepository).findById("conv123");
        verify(messageRepository, never()).save(any());
    }
}