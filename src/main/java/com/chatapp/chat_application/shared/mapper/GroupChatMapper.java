package com.chatapp.chat_application.shared.mapper;

import com.chatapp.chat_application.application.dto.response.group.GroupChatResponse;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.model.conversation.GroupChat;
import com.chatapp.chat_application.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GroupChatMapper {
    
    private final UserRepositoryPort userRepository;
    
    public GroupChatResponse toResponse(GroupChat groupChat) {
        if (groupChat == null) {
            return null;
        }
        
        List<User> members = userRepository.findByIds(groupChat.getMemberIds());
        
        List<GroupChatResponse.MemberInfo> memberInfos = members.stream()
                .map(user -> GroupChatResponse.MemberInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .displayName(user.getDisplayName())
                        .avatar(user.getAvatar())
                        .isAdmin(groupChat.getAdminIds().contains(user.getId()))
                        .joinedAt(groupChat.getJoinedAt().get(user.getId()))
                        .build())
                .collect(Collectors.toList());
        
        return GroupChatResponse.builder()
                .id(groupChat.getId())
                .conversationId(groupChat.getConversationId())
                .name(groupChat.getName())
                .description(groupChat.getDescription())
                .avatar(groupChat.getAvatar())
                .createdBy(groupChat.getCreatedBy())
                .adminIds(groupChat.getAdminIds())
                .members(memberInfos)
                .maxMembers(groupChat.getMaxMembers())
                .allowMemberAddOthers(groupChat.isAllowMemberAddOthers())
                .allowMemberEditInfo(groupChat.isAllowMemberEditInfo())
                .createdAt(groupChat.getCreatedAt())
                .updatedAt(groupChat.getUpdatedAt())
                .build();
    }
}