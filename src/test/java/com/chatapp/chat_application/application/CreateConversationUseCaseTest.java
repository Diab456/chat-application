package com.chatapp.chat_application.application;

import com.chatapp.chat_application.application.dto.request.conversation.CreateConversationRequest;
import com.chatapp.chat_application.application.dto.response.conversation.ConversationResponse;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.application.usecase.conversation.CreateConversationUseCase;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.ConversationType;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.domain.service.ConversationDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateConversationUseCaseTest {
    
    @Mock
    private ConversationRepositoryPort conversationRepository;
    
    @Mock
    private UserRepositoryPort userRepository;
    
    @Mock
    private ConversationDomainService conversationDomainService;
    
    private CreateConversationUseCase createConversationUseCase;
    
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        createConversationUseCase = new CreateConversationUseCase(
            conversationRepository, 
            userRepository, 
            conversationDomainService
        );
    }
    
    @Test
    void testExecute_CreatePrivateConversation() {
        CreateConversationRequest request = CreateConversationRequest.builder()
                .userId1("user1")
                .userId2("user2")
                .build();
        
        User user1 = User.builder()
                .id("user1")
                .username("user1")
                .email("user1@test.com")
                .status(UserStatus.ONLINE)
                .build();
        
        User user2 = User.builder()
                .id("user2")
                .username("user2")
                .email("user2@test.com")
                .status(UserStatus.ONLINE)
                .build();
        
        Conversation savedConversation = Conversation.builder()
                .id("conv123")
                .type(ConversationType.PRIVATE)
                .participants(new ArrayList<>(Arrays.asList("user1", "user2")))
                .createdAt(LocalDateTime.now())
                .build();
        
        when(userRepository.findById("user1")).thenReturn(Optional.of(user1));
        when(userRepository.findById("user2")).thenReturn(Optional.of(user2));
        when(conversationRepository.findByParticipants("user1", "user2")).thenReturn(Optional.empty());
        when(conversationRepository.save(any(Conversation.class))).thenReturn(savedConversation);
        
        ConversationResponse response = createConversationUseCase.execute(request);
        
        assertNotNull(response);
        assertEquals("conv123", response.getId());
        assertEquals("PRIVATE", response.getType());
        
        verify(userRepository).findById("user2");
        verify(conversationRepository).save(any(Conversation.class));
    }
    
    @Test
    void testExecute_ConversationAlreadyExists() {
        CreateConversationRequest request = CreateConversationRequest.builder()
                .userId1("user1")
                .userId2("user2")
                .build();
        
        Conversation existingConversation = Conversation.builder()
                .id("conv123")
                .type(ConversationType.PRIVATE)
                .participants(Arrays.asList("user1", "user2"))
                .createdAt(LocalDateTime.now())
                .build();
        
        when(conversationRepository.findByParticipants("user1", "user2")).thenReturn(Optional.of(existingConversation));
        
        ConversationResponse response = createConversationUseCase.execute(request);
        
        assertNotNull(response);
        assertEquals("conv123", response.getId());
        
        verify(conversationRepository).findByParticipants("user1", "user2");
        verify(conversationRepository, never()).save(any());
    }
    
    @Test
    void testExecute_UserNotFound() {
        CreateConversationRequest request = CreateConversationRequest.builder()
                .userId1("user1")
                .userId2("user2")
                .build();
        
        when(userRepository.findById("user2")).thenReturn(Optional.empty());
        
        Exception exception = assertThrows(RuntimeException.class, () -> createConversationUseCase.execute(request));
        assertNotNull(exception);
        
        verify(userRepository).findById("user2");
        verify(conversationRepository, never()).save(any());
    }
}