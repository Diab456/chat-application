package com.chatapp.chat_application.integration;

import com.chatapp.chat_application.application.usecase.presence.UpdateUserPresenceUseCase;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.infrastructure.adapter.cache.RedisOnlineUsersCache;
import com.chatapp.chat_application.infrastructure.adapter.cache.RedisUserPresenceCache;
import com.chatapp.chat_application.infrastructure.persistence.document.UserDocument;
import com.chatapp.chat_application.infrastructure.persistence.repository.UserMongoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class PresenceIntegrationTest {

    @Autowired
    private UpdateUserPresenceUseCase updateUserPresenceUseCase;

    @Autowired
    private UserMongoRepository userRepository;

    @Autowired
    private RedisUserPresenceCache presenceCache;

    @Autowired
    private RedisOnlineUsersCache onlineUsersCache;

    private UserDocument savedUser;

    @BeforeEach
    public void setUp() {
        userRepository.deleteAll();

        UserDocument user = new UserDocument();
        user.setUsername("testuser");
        user.setEmail("test@test.com");
        user.setPassword("password");
        user.setStatus(UserStatus.OFFLINE.name());
        user.setCreatedAt(LocalDateTime.now());

        savedUser = userRepository.save(user);
    }

    @AfterEach
    public void tearDown() {
        if (savedUser != null && savedUser.getId() != null) {
            presenceCache.deletePresence(savedUser.getId());
            onlineUsersCache.removeOnlineUser(savedUser.getId());
        }
        userRepository.deleteAll();
    }

    @Test
    void testUpdateUserPresenceToOnline() {
        updateUserPresenceUseCase.execute(savedUser.getId(), "ONLINE", "session123");

        boolean isOnline = onlineUsersCache.isUserOnline(savedUser.getId());

        assertTrue(isOnline);
    }

    @Test
    void testUpdateUserPresenceToOffline() {
        updateUserPresenceUseCase.execute(savedUser.getId(), "ONLINE", "session123");
        updateUserPresenceUseCase.executeOffline(savedUser.getId());

        boolean isOnline = onlineUsersCache.isUserOnline(savedUser.getId());

        assertFalse(isOnline);
    }
}