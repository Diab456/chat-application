package com.chatapp.chat_application.domain;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.domain.service.PresenceDomainService;

class PresenceDomainServiceTest {
    
    private PresenceDomainService presenceDomainService;
    
    @BeforeEach
    public void setUp() {
        presenceDomainService = new PresenceDomainService();
    }
    
    @Test
    void testDetermineStatus_Online() {
        LocalDateTime recentTime = LocalDateTime.now().minusMinutes(2);
        
        UserStatus status = presenceDomainService.determineStatus(recentTime);
        
        assertEquals(UserStatus.ONLINE, status);
    }
    
    @Test
    void testDetermineStatus_Away() {
        LocalDateTime awayTime = LocalDateTime.now().minusMinutes(10);
        
        UserStatus status = presenceDomainService.determineStatus(awayTime);
        
        assertEquals(UserStatus.AWAY, status);
    }
    
    @Test
    void testDetermineStatus_Offline() {
        LocalDateTime offlineTime = LocalDateTime.now().minusHours(2);
        
        UserStatus status = presenceDomainService.determineStatus(offlineTime);
        
        assertEquals(UserStatus.OFFLINE, status);
    }
    
    @Test
    void testDetermineStatus_NullLastSeen() {
        UserStatus status = presenceDomainService.determineStatus(null);
        
        assertEquals(UserStatus.OFFLINE, status);
    }
    
    @Test
    void testIsUserActive_Active() {
        LocalDateTime recentTime = LocalDateTime.now().minusMinutes(2);
        
        boolean isActive = presenceDomainService.isUserActive(recentTime);
        
        assertTrue(isActive);
    }
    
    @Test
    void testIsUserActive_Inactive() {
        LocalDateTime oldTime = LocalDateTime.now().minusMinutes(10);
        
        boolean isActive = presenceDomainService.isUserActive(oldTime);
        
        assertFalse(isActive);
    }
    
    @Test
    void testGetLastSeenText_JustNow() {
        LocalDateTime now = LocalDateTime.now();
        
        String text = presenceDomainService.getLastSeenText(now);
        
        assertEquals("Just now", text);
    }
    
    @Test
    void testGetLastSeenText_MinutesAgo() {
        LocalDateTime time = LocalDateTime.now().minusMinutes(5);
        
        String text = presenceDomainService.getLastSeenText(time);
        
        assertTrue(text.contains("minutes ago"));
    }
    
    @Test
    void testGetLastSeenText_HoursAgo() {
        LocalDateTime time = LocalDateTime.now().minusHours(2);
        
        String text = presenceDomainService.getLastSeenText(time);
        
        assertTrue(text.contains("hours ago"));
    }
}