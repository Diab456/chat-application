package com.chatapp.chat_application.infrastructure.persistence.mapper;

import com.chatapp.chat_application.domain.model.conversation.GroupChat;
import com.chatapp.chat_application.infrastructure.persistence.document.GroupChatDocument;
import org.springframework.stereotype.Component;

@Component
public class GroupChatDocumentMapper {
    
    public GroupChatDocument toDocument(GroupChat groupChat) {
        if (groupChat == null) {
            return null;
        }
        
        return GroupChatDocument.builder()
                .id(groupChat.getId())
                .conversationId(groupChat.getConversationId())
                .name(groupChat.getName())
                .description(groupChat.getDescription())
                .avatar(groupChat.getAvatar())
                .createdBy(groupChat.getCreatedBy())
                .adminIds(groupChat.getAdminIds())
                .memberIds(groupChat.getMemberIds())
                .joinedAt(groupChat.getJoinedAt())
                .maxMembers(groupChat.getMaxMembers())
                .allowMemberAddOthers(groupChat.isAllowMemberAddOthers())
                .allowMemberEditInfo(groupChat.isAllowMemberEditInfo())
                .createdAt(groupChat.getCreatedAt())
                .updatedAt(groupChat.getUpdatedAt())
                .build();
    }
    
    public GroupChat toDomain(GroupChatDocument document) {
        if (document == null) {
            return null;
        }
        
        return GroupChat.builder()
                .id(document.getId())
                .conversationId(document.getConversationId())
                .name(document.getName())
                .description(document.getDescription())
                .avatar(document.getAvatar())
                .createdBy(document.getCreatedBy())
                .adminIds(document.getAdminIds())
                .memberIds(document.getMemberIds())
                .joinedAt(document.getJoinedAt())
                .maxMembers(document.getMaxMembers())
                .allowMemberAddOthers(document.isAllowMemberAddOthers())
                .allowMemberEditInfo(document.isAllowMemberEditInfo())
                .createdAt(document.getCreatedAt())
                .updatedAt(document.getUpdatedAt())
                .build();
    }
}