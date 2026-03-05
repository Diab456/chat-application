package com.chatapp.chat_application.application.dto.response.group;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupChatResponse {
    
    private String id;
    private String conversationId;
    private String name;
    private String description;
    private String avatar;
    private String createdBy;
    private List<MemberInfo> members;
    private Integer memberCount;
    private List<String> adminIds;
    private Integer maxMembers;
    private boolean allowMemberAddOthers;
    private boolean allowMemberEditInfo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberInfo {
        private String id;
        private String username;
        private String displayName;
        private String avatar;
        private String status;
        private boolean isAdmin;
        private boolean isCreator;
        private LocalDateTime joinedAt;
    }
}