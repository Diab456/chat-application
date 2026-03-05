package com.chatapp.chat_application.application;

import com.chatapp.chat_application.application.port.out.CacheServicePort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.application.usecase.presence.UpdateUserPresenceUseCase;
import com.chatapp.chat_application.domain.event.UserPresenceEvent;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.domain.service.PresenceDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class UpdateUserPresenceUseCaseTest {
    
    @Mock
    private UserRepositoryPort userRepository;
    
    @Mock
    private CacheServicePort cacheService;
    
    @Mock
    private MessageQueuePort messageQueue;
    
    @Mock
    private PresenceDomainService presenceDomainService;
    
    private UpdateUserPresenceUseCase updateUserPresenceUseCase;
    
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        updateUserPresenceUseCase = new UpdateUserPresenceUseCase(
            userRepository,
            cacheService,
            messageQueue,
            presenceDomainService
        );
    }
    
    @Test
    void testExecute_UpdateToOnline() {
        String userId = "user1";
        String status = "ONLINE";
        String sessionId = "session123";
        
        User user = User.builder()
                .id(userId)
                .username("testuser")
                .email("test@example.com")
                .status(UserStatus.OFFLINE)
                .lastSeen(LocalDateTime.now().minusMinutes(10))
                .build();
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        updateUserPresenceUseCase.execute(userId, status, sessionId);
        
        verify(userRepository).findById(userId);
        verify(userRepository).save(any(User.class));
        verify(cacheService).set(eq("presence:" + userId), eq(status), anyLong());
        verify(messageQueue).publishPresenceEvent(any(UserPresenceEvent.class));
    }
    
    @Test
    void testExecute_UpdateToOffline() {
        String userId = "user1";
        String status = "OFFLINE";
        String sessionId = "session123";
        
        User user = User.builder()
                .id(userId)
                .username("testuser")
                .email("test@example.com")
                .status(UserStatus.ONLINE)
                .lastSeen(LocalDateTime.now())
                .build();
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        updateUserPresenceUseCase.execute(userId, status, sessionId);
        
        verify(userRepository).findById(userId);
        verify(userRepository).save(any(User.class));
        verify(cacheService).set(eq("presence:" + userId), eq(status), anyLong());
        verify(messageQueue).publishPresenceEvent(any(UserPresenceEvent.class));
    }
    
    @Test
    void testExecute_UserNotFound() {
        String userId = "user1";
        String status = "ONLINE";
        String sessionId = "session123";
        
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        
        Exception exception = assertThrows(RuntimeException.class, () -> 
            updateUserPresenceUseCase.execute(userId, status, sessionId)
        );
        assertNotNull(exception);
        
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any());
        verify(messageQueue, never()).publishPresenceEvent(any());
    }
    
    @Test
    void testExecute_InvalidStatus() {
        String userId = "user1";
        String status = "INVALID_STATUS";
        String sessionId = "session123";
        
        User user = User.builder()
                .id(userId)
                .username("testuser")
                .email("test@example.com")
                .status(UserStatus.OFFLINE)
                .build();
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        
        Exception exception = assertThrows(RuntimeException.class, () -> 
            updateUserPresenceUseCase.execute(userId, status, sessionId)
        );
        assertNotNull(exception);
        
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any());
    }
}