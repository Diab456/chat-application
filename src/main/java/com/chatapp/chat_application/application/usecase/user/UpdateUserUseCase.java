package com.chatapp.chat_application.application.usecase.user;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.chatapp.chat_application.application.dto.response.auth.UserResponse;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.exception.UserNotFoundException;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.shared.mapper.UserMapper;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateUserUseCase {

    private final UserRepositoryPort userRepository;
    private final UserMapper userMapper;

    @Caching(evict = {
        @CacheEvict(value = "users", key = "#userId"),
        @CacheEvict(value = "users", key = "'email:' + #result.email"),
        @CacheEvict(value = "users", key = "'username:' + #result.username"),
        @CacheEvict(value = "userProfiles", key = "#userId")
    })
    @Timed(value = "user.update", description = "Time to update user")
    public UserResponse execute(String userId, String displayName, String avatar) {
        log.info("Updating user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.byId(userId));

        if (displayName != null && !displayName.trim().isEmpty()) {
            user.setDisplayName(displayName);
        }
        if (avatar != null && !avatar.trim().isEmpty()) {
            user.setAvatar(avatar);
        }
        user.setUpdatedAt(java.time.LocalDateTime.now());

        User updatedUser = userRepository.save(user);

        return userMapper.toResponse(updatedUser);
    }
}