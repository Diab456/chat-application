package com.chatapp.chat_application.infrastructure.persistence.mapper;

import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.infrastructure.persistence.document.UserDocument;

@Component
public class UserDocumentMapper {
    
    @Nullable
    public UserDocument toDocument(@Nullable User user) {
        if (user == null) {
            return null;
        }
        
        return UserDocument.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword())
                .displayName(user.getDisplayName())
                .avatar(user.getAvatar())
                .status(user.getStatus() != null ? user.getStatus().name() : null)
                .lastSeen(user.getLastSeen())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
    
    @Nullable
    public User toDomain(@Nullable UserDocument document) {
        if (document == null) {
            return null;
        }
        
        return User.builder()
                .id(document.getId())
                .username(document.getUsername())
                .email(document.getEmail())
                .password(document.getPassword())
                .displayName(document.getDisplayName())
                .avatar(document.getAvatar())
                .status(document.getStatus() != null ? UserStatus.fromString(document.getStatus()) : UserStatus.OFFLINE)
                .lastSeen(document.getLastSeen())
                .createdAt(document.getCreatedAt())
                .updatedAt(document.getUpdatedAt())
                .build();
    }
}