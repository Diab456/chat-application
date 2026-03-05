package com.chatapp.chat_application.application.usecase.auth;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.chatapp.chat_application.application.dto.request.auth.RegisterRequest;
import com.chatapp.chat_application.application.dto.response.auth.UserResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.domain.service.UserDomainService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegisterUserUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserDomainService userDomainService;

    public UserResponse execute(RegisterRequest request) {
        log.info("Registering new user with username: {}", request.getUsername());

        validateRequest(request);
        checkUserNotExists(request.getEmail(), request.getUsername());

        User user = buildUser(request);

        if (!userDomainService.canRegister(user)) {
            throw new ValidationException("User validation failed");
        }

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        log.info("User registered successfully with ID: {}", savedUser.getId());

        return mapToResponse(savedUser);
    }

    private void validateRequest(RegisterRequest request) {
        if (request == null) {
            throw new ValidationException("Registration request cannot be null");
        }
        if (!userDomainService.isValidEmail(request.getEmail())) {
            throw new ValidationException("Invalid email format");
        }
        if (!userDomainService.isValidUsername(request.getUsername())) {
            throw new ValidationException("Username must be 3-20 characters and contain only letters, numbers, and underscores");
        }
        if (!userDomainService.isValidPassword(request.getPassword())) {
            throw new ValidationException("Password must be at least 8 characters with uppercase, lowercase, digit, and special character");
        }
    }

    private void checkUserNotExists(String email, String username) {
        if (userRepository.existsByEmail(email)) {
            throw new ValidationException("Email already registered");
        }
        if (userRepository.existsByUsername(username)) {
            throw new ValidationException("Username already taken");
        }
    }

    private User buildUser(RegisterRequest request) {
        return User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .displayName(request.getDisplayName() != null ? request.getDisplayName() : request.getUsername())
                .status(UserStatus.OFFLINE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .avatar(user.getAvatar())
                .status(user.getStatus().name())
                .createdAt(user.getCreatedAt())
                .build();
    }
}