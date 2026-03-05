package com.chatapp.chat_application.domain;

import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.domain.service.UserDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserDomainServiceTest {
    
    private UserDomainService userDomainService;
    
    @BeforeEach
    public void setUp() {
        userDomainService = new UserDomainService();
    }
    
    @Test
    void testCreateUser() {
        User user = userDomainService.createUser(
            "testuser",
            "test@example.com",
            "encodedPassword123"
        );
        
        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("encodedPassword123", user.getPassword());
        assertEquals(UserStatus.OFFLINE, user.getStatus());
        assertNotNull(user.getCreatedAt());
    }
    
    @Test
    void testUpdateStatus() {
        User user = User.builder()
            .id("user123")
            .username("testuser")
            .email("test@example.com")
            .password("encoded")
            .status(UserStatus.OFFLINE)
            .build();
        
        userDomainService.updateStatus(user, UserStatus.ONLINE);
        
        assertEquals(UserStatus.ONLINE, user.getStatus());
    }
    
    @Test
    void testUpdateLastSeen() {
        User user = User.builder()
            .id("user123")
            .username("testuser")
            .email("test@example.com")
            .password("encoded")
            .status(UserStatus.ONLINE)
            .build();
        
        LocalDateTime before = LocalDateTime.now();
        userDomainService.updateLastSeen(user);
        LocalDateTime after = LocalDateTime.now();
        
        assertNotNull(user.getLastSeen());
        assertTrue(user.getLastSeen().isAfter(before.minusSeconds(1)));
        assertTrue(user.getLastSeen().isBefore(after.plusSeconds(1)));
    }
    
    @Test
    void testUpdateProfile() {
        User user = User.builder()
            .id("user123")
            .username("testuser")
            .email("test@example.com")
            .password("encoded")
            .build();
        
        userDomainService.updateProfile(user, "New Display Name", "http://avatar.url");
        
        assertEquals("New Display Name", user.getDisplayName());
        assertEquals("http://avatar.url", user.getAvatar());
    }
    
    @Test
    void testIsOnline() {
        User onlineUser = User.builder()
            .id("user123")
            .username("testuser")
            .status(UserStatus.ONLINE)
            .build();
        
        User offlineUser = User.builder()
            .id("user456")
            .username("testuser2")
            .status(UserStatus.OFFLINE)
            .build();
        
        assertTrue(userDomainService.isOnline(onlineUser));
        assertFalse(userDomainService.isOnline(offlineUser));
    }
}