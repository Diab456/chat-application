package com.chatapp.chat_application.application.usecase.user;

import com.chatapp.chat_application.application.dto.response.auth.UserResponse;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.shared.mapper.UserMapper;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BatchGetUsersUseCase {
    
    private final UserRepositoryPort userRepository;
    private final UserMapper userMapper;
    
    @Cacheable(value = "users", key = "'batch:' + #userIds.hashCode()", unless = "#result.isEmpty()")
    @Transactional(readOnly = true)
    @Timed(value = "user.batch.get", description = "Time to batch get users")
    public List<UserResponse> execute(List<String> userIds) {
        log.debug("Batch getting {} users", userIds.size());
        
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }
        
        // Single query to get all users (prevents N+1)
        List<User> users = userRepository.findByIds(userIds);
        
        return users.stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }
}