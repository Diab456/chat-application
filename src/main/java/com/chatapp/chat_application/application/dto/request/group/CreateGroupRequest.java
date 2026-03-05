package com.chatapp.chat_application.application.dto.request.group;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateGroupRequest {
    
    private String creatorId;
    private String name;
    private String description;
    private String avatar;
    private String[] memberIds;
    private Boolean allowMemberAddOthers;
    private Boolean allowMemberEditInfo;
}