package com.chatapp.chat_application.application.usecase.group;

import com.chatapp.chat_application.application.dto.response.group.GroupChatResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.GroupChatRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.GroupChat;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.service.ConversationDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * RemoveMemberUseCase
 * Removes a member from a group chat
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RemoveMemberUseCase {
    
    private final GroupChatRepositoryPort groupRepository;
    private final ConversationRepositoryPort conversationRepository;
    private final UserRepositoryPort userRepository;
    private final MessageQueuePort messageQueue;
    private final ConversationDomainService conversationDomainService;
    
    @Transactional
    public GroupChatResponse execute(String groupId, String removerId, String memberId) {
        log.info("Removing member {} from group {} by user {}", memberId, groupId, removerId);
        
        validateInput(groupId, removerId, memberId);
        
        GroupChat group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ValidationException("Group not found"));
        
        Conversation conversation = conversationRepository.findById(group.getConversationId())
                .orElseThrow(() -> new ValidationException("Conversation not found"));
        
        if (!conversationDomainService.canRemoveGroupMember(group, removerId, memberId)) {
            throw new ValidationException("User does not have permission to remove members or cannot remove this member");
        }
        
        User removedUser = userRepository.findById(memberId).orElse(null);
        
        if (!group.isMember(memberId)) {
            throw new ValidationException("User is not a member of this group");
        }
        
        if (group.isCreator(memberId)) {
            throw new ValidationException("Cannot remove group creator");
        }
        
        group.removeMember(memberId);
        
        conversation.removeParticipant(memberId);
        
        groupRepository.save(group);
        conversationRepository.save(conversation);
        
        notifyMemberRemoved(group, removerId, removedUser);
        
        log.info("Member {} removed from group {} successfully", memberId, groupId);
        
        return mapToResponse(group);
    }
    
    @Transactional
    public GroupChatResponse promoteToAdmin(String groupId, String promoterId, String memberId) {
        log.info("Promoting member {} to admin in group {} by user {}", memberId, groupId, promoterId);
        
        validateInput(groupId, promoterId, memberId);
        
        GroupChat group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ValidationException("Group not found"));
        
        if (!group.isAdmin(promoterId)) {
            throw new ValidationException("Only admins can promote members");
        }
        
        if (!group.isMember(memberId)) {
            throw new ValidationException("User is not a member of this group");
        }
        
        if (group.isAdmin(memberId)) {
            throw new ValidationException("User is already an admin");
        }
        
        group.promoteToAdmin(memberId, promoterId);
        groupRepository.save(group);
        
        notifyMemberPromoted(group, promoterId, memberId);
        
        log.info("Member {} promoted to admin successfully", memberId);
        
        return mapToResponse(group);
    }
    
    @Transactional
    public GroupChatResponse demoteFromAdmin(String groupId, String demoterId, String adminId) {
        log.info("Demoting admin {} in group {} by user {}", adminId, groupId, demoterId);
        
        validateInput(groupId, demoterId, adminId);
        
        GroupChat group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ValidationException("Group not found"));
        
        if (!group.isCreator(demoterId)) {
            throw new ValidationException("Only group creator can demote admins");
        }
        
        if (!group.isAdmin(adminId)) {
            throw new ValidationException("User is not an admin");
        }
        
        if (group.isCreator(adminId)) {
            throw new ValidationException("Cannot demote group creator");
        }
        
        group.demoteFromAdmin(adminId, demoterId);
        groupRepository.save(group);
        
        notifyMemberDemoted(group, demoterId, adminId);
        
        log.info("Admin {} demoted successfully", adminId);
        
        return mapToResponse(group);
    }
    
    private void validateInput(String groupId, String removerId, String memberId) {
        if (groupId == null || groupId.trim().isEmpty()) {
            throw new ValidationException("Group ID is required");
        }
        
        if (removerId == null || removerId.trim().isEmpty()) {
            throw new ValidationException("Remover ID is required");
        }
        
        if (memberId == null || memberId.trim().isEmpty()) {
            throw new ValidationException("Member ID is required");
        }
    }
    
    private void notifyMemberRemoved(GroupChat group, String removerId, User removedUser) {
        User remover = userRepository.findById(removerId).orElse(null);
        
        var notification = new HashMap<String, Object>();
        notification.put("action", "member_removed");
        notification.put("groupId", group.getId());
        notification.put("conversationId", group.getConversationId());
        notification.put("groupName", group.getName());
        notification.put("removedBy", removerId);
        notification.put("removedByName", remover != null ? remover.getDisplayName() : "Unknown");
        notification.put("removedMemberId", removedUser != null ? removedUser.getId() : "Unknown");
        notification.put("removedMemberName", removedUser != null ? removedUser.getDisplayName() : "Unknown");
        notification.put("memberCount", group.getMemberCount());
        notification.put("timestamp", LocalDateTime.now());
        
        for (String member : group.getMemberIds()) {
            messageQueue.sendToUser(member, notification);
        }
        
        if (removedUser != null) {
            messageQueue.sendToUser(removedUser.getId(), notification);
        }
    }
    
    private void notifyMemberPromoted(GroupChat group, String promoterId, String promotedId) {
        User promoter = userRepository.findById(promoterId).orElse(null);
        User promoted = userRepository.findById(promotedId).orElse(null);
        
        var notification = new HashMap<String, Object>();
        notification.put("action", "member_promoted");
        notification.put("groupId", group.getId());
        notification.put("promotedBy", promoterId);
        notification.put("promotedByName", promoter != null ? promoter.getDisplayName() : "Unknown");
        notification.put("promotedMemberId", promotedId);
        notification.put("promotedMemberName", promoted != null ? promoted.getDisplayName() : "Unknown");
        notification.put("timestamp", LocalDateTime.now());
        
        for (String member : group.getMemberIds()) {
            messageQueue.sendToUser(member, notification);
        }
    }
    
    private void notifyMemberDemoted(GroupChat group, String demoterId, String demotedId) {
        User demoter = userRepository.findById(demoterId).orElse(null);
        User demoted = userRepository.findById(demotedId).orElse(null);
        
        var notification = new HashMap<String, Object>();
        notification.put("action", "member_demoted");
        notification.put("groupId", group.getId());
        notification.put("demotedBy", demoterId);
        notification.put("demotedByName", demoter != null ? demoter.getDisplayName() : "Unknown");
        notification.put("demotedMemberId", demotedId);
        notification.put("demotedMemberName", demoted != null ? demoted.getDisplayName() : "Unknown");
        notification.put("timestamp", LocalDateTime.now());
        
        for (String member : group.getMemberIds()) {
            messageQueue.sendToUser(member, notification);
        }
    }
    
    private GroupChatResponse mapToResponse(GroupChat group) {
        List<User> members = userRepository.findByIds(group.getMemberIds());
        
        List<GroupChatResponse.MemberInfo> memberInfos = new ArrayList<>();
        for (User member : members) {
            memberInfos.add(GroupChatResponse.MemberInfo.builder()
                    .id(member.getId())
                    .username(member.getUsername())
                    .displayName(member.getDisplayName())
                    .avatar(member.getAvatar())
                    .status(member.getStatus().name())
                    .isAdmin(group.isAdmin(member.getId()))
                    .isCreator(group.isCreator(member.getId()))
                    .joinedAt(group.getMemberJoinedAt(member.getId()))
                    .build());
        }
        
        return GroupChatResponse.builder()
                .id(group.getId())
                .conversationId(group.getConversationId())
                .name(group.getName())
                .description(group.getDescription())
                .avatar(group.getAvatar())
                .createdBy(group.getCreatedBy())
                .members(memberInfos)
                .memberCount(group.getMemberCount())
                .adminIds(group.getAdminIds())
                .maxMembers(group.getMaxMembers())
                .allowMemberAddOthers(group.isAllowMemberAddOthers())
                .allowMemberEditInfo(group.isAllowMemberEditInfo())
                .createdAt(group.getCreatedAt())
                .updatedAt(group.getUpdatedAt())
                .build();
    }
}