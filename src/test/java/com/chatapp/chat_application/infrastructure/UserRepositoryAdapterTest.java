package com.chatapp.chat_application.infrastructure;

import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.infrastructure.adapter.repository.UserRepositoryAdapter;
import com.chatapp.chat_application.infrastructure.persistence.document.UserDocument;
import com.chatapp.chat_application.infrastructure.persistence.mapper.UserDocumentMapper;
import com.chatapp.chat_application.infrastructure.persistence.repository.UserMongoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class UserRepositoryAdapterTest {
    
    @Mock
    private UserMongoRepository mongoRepository;
    
    @Mock
    private UserDocumentMapper mapper;
    
    @InjectMocks
    private UserRepositoryAdapter userRepositoryAdapter;
    
    @BeforeEach
    public void setUp() {
    }
    
    @Test
    void testSave() {
        User user = User.builder()
                .id("user123")
                .username("testuser")
                .email("test@example.com")
                .status(UserStatus.ONLINE)
                .createdAt(LocalDateTime.now())
                .build();
        
        UserDocument document = new UserDocument();
        document.setId("user123");
        document.setUsername("testuser");
        
        when(mapper.toDocument(any(User.class))).thenReturn(document);
        when(mongoRepository.save(any(UserDocument.class))).thenReturn(document);
        when(mapper.toDomain(any(UserDocument.class))).thenReturn(user);
        
        User result = userRepositoryAdapter.save(user);
        
        assertNotNull(result);
        assertEquals("user123", result.getId());
        verify(mongoRepository).save(any(UserDocument.class));
    }
    
    @Test
    void testFindById() {
        String userId = "user123";
        
        UserDocument document = new UserDocument();
        document.setId(userId);
        document.setUsername("testuser");
        
        User user = User.builder()
                .id(userId)
                .username("testuser")
                .email("test@example.com")
                .build();
        
        when(mongoRepository.findById(userId)).thenReturn(Optional.of(document));
        when(mapper.toDomain(any(UserDocument.class))).thenReturn(user);
        
        Optional<User> result = userRepositoryAdapter.findById(userId);
        
        assertTrue(result.isPresent());
        assertEquals(userId, result.get().getId());
        verify(mongoRepository).findById(userId);
    }
    
    @Test
    void testFindByEmail() {
        String email = "test@example.com";
        
        UserDocument document = new UserDocument();
        document.setId("user123");
        document.setEmail(email);
        
        User user = User.builder()
                .id("user123")
                .email(email)
                .build();
        
        when(mongoRepository.findByEmail(email)).thenReturn(Optional.of(document));
        when(mapper.toDomain(any(UserDocument.class))).thenReturn(user);
        
        Optional<User> result = userRepositoryAdapter.findByEmail(email);
        
        assertTrue(result.isPresent());
        assertEquals(email, result.get().getEmail());
        verify(mongoRepository).findByEmail(email);
    }
    
    @Test
    void testExistsByEmail() {
        String email = "test@example.com";
        
        when(mongoRepository.existsByEmail(email)).thenReturn(true);
        
        boolean result = userRepositoryAdapter.existsByEmail(email);
        
        assertTrue(result);
        verify(mongoRepository).existsByEmail(email);
    }
    
    @Test
    void testFindByIds() {
        List<String> ids = Arrays.asList("user1", "user2");
        
        UserDocument doc1 = new UserDocument();
        doc1.setId("user1");
        
        UserDocument doc2 = new UserDocument();
        doc2.setId("user2");
        
        User user1 = User.builder().id("user1").build();
        User user2 = User.builder().id("user2").build();
        
        when(mongoRepository.findByIdIn(ids)).thenReturn(Arrays.asList(doc1, doc2));
        when(mapper.toDomain(any(UserDocument.class))).thenReturn(user1).thenReturn(user2);
        
        List<User> result = userRepositoryAdapter.findByIds(ids);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mongoRepository).findByIdIn(ids);
    }
    
    @Test
    void testDelete() {
        String userId = "user123";
        
        userRepositoryAdapter.delete(userId);
        
        verify(mongoRepository).deleteById(userId);
    }
}