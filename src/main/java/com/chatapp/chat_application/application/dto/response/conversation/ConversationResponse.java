package com.chatapp.chat_application.application.dto.response.conversation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationResponse {
    
    private String id;
    private String type;
    private List<ParticipantInfo> participants;
    private Integer participantCount;
    private String createdBy;
    private Integer unreadCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean archived;
    private boolean muted;
    private String groupName;
    private String groupAvatar;
    private String groupDescription;
    private List<String> adminIds;
    private Integer maxMembers;
    private Boolean allowMemberAddOthers;
    private Boolean allowMemberEditInfo;
    private LastMessageInfo lastMessage;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParticipantInfo {
        private String id;
        private String username;
        private String displayName;
        private String avatar;
        private String status;
        private LocalDateTime lastSeen;
        private Boolean isAdmin;
        private Boolean isCreator;
        private LocalDateTime joinedAt;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LastMessageInfo {
        private String id;
        private String content;
        private String senderId;
        private String senderName;
        private String senderAvatar;
        private String type;
        private String status;
        private LocalDateTime timestamp;
    }
}