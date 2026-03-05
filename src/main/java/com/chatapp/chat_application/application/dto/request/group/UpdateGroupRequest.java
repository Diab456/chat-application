package com.chatapp.chat_application.application.dto.request.group;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateGroupRequest {
    
    private String groupId;
    private String userId;
    private String name;
    private String description;
    private String avatar;
    private Boolean allowMemberAddOthers;
    private Boolean allowMemberEditInfo;
}