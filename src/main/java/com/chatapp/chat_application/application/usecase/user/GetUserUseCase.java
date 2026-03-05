package com.chatapp.chat_application.application.usecase.user;

import com.chatapp.chat_application.application.dto.response.auth.UserResponse;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.exception.UserNotFoundException;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.shared.mapper.UserMapper;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetUserUseCase {
    
    private final UserRepositoryPort userRepository;
    private final UserMapper userMapper;
    
    @Cacheable(value = "users", key = "#userId", unless = "#result == null")
    @Transactional(readOnly = true)
    @Timed(value = "user.get", description = "Time to get user by ID")
    public UserResponse execute(String userId) {
        log.debug("Getting user by ID: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.byId(userId));
        
        return userMapper.toResponse(user);
    }
    
    @Cacheable(value = "users", key = "'email:' + #email", unless = "#result == null")
    @Transactional(readOnly = true)
    @Timed(value = "user.get.by.email", description = "Time to get user by email")
    public UserResponse executeByEmail(String email) {
        log.debug("Getting user by email: {}", email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));
        
        return userMapper.toResponse(user);
    }
    
    @Cacheable(value = "users", key = "'username:' + #username", unless = "#result == null")
    @Transactional(readOnly = true)
    @Timed(value = "user.get.by.username", description = "Time to get user by username")
    public UserResponse executeByUsername(String username) {
        log.debug("Getting user by username: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> UserNotFoundException.byUsername(username));
        
        return userMapper.toResponse(user);
    }
}