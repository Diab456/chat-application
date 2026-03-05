package com.chatapp.chat_application.application.usecase.group;

import com.chatapp.chat_application.application.dto.request.group.UpdateGroupRequest;
import com.chatapp.chat_application.application.dto.response.group.GroupChatResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.GroupChatRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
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
 * UpdateGroupUseCase
 * Handles group information updates with authorization
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateGroupUseCase {
    
    private final GroupChatRepositoryPort groupRepository;
    private final UserRepositoryPort userRepository;
    private final MessageQueuePort messageQueue;
    private final ConversationDomainService conversationDomainService;
    
    @Transactional
    public GroupChatResponse execute(UpdateGroupRequest request) {
        log.info("Updating group {} by user {}", request.getGroupId(), request.getUserId());
        
        // 1. Validate request
        validateRequest(request);
        
        // 2. Find group
        GroupChat group = groupRepository.findById(request.getGroupId())
                .orElseThrow(() -> new ValidationException("Group not found"));
        
        // 3. Verify user can edit group info
        if (!conversationDomainService.canUpdateGroupInfo(group, request.getUserId())) {
            throw new ValidationException("User does not have permission to update group information");
        }
        
        // 4. Track changes for notification
        boolean hasChanges = false;
        StringBuilder changes = new StringBuilder();
        
        // 5. Update name if provided
        if (request.getName() != null && !request.getName().equals(group.getName())) {
            group.setName(request.getName());
            hasChanges = true;
            changes.append("Name updated. ");
        }
        
        // 6. Update description if provided
        if (request.getDescription() != null && !request.getDescription().equals(group.getDescription())) {
            group.setDescription(request.getDescription());
            hasChanges = true;
            changes.append("Description updated. ");
        }
        
        // 7. Update avatar if provided
        if (request.getAvatar() != null && !request.getAvatar().equals(group.getAvatar())) {
            group.setAvatar(request.getAvatar());
            hasChanges = true;
            changes.append("Avatar updated. ");
        }
        
        // 8. Update permissions (admin only)
        if (group.isAdmin(request.getUserId())) {
            if (request.getAllowMemberAddOthers() != null && 
                request.getAllowMemberAddOthers() != group.isAllowMemberAddOthers()) {
                group.setAllowMemberAddOthers(request.getAllowMemberAddOthers());
                hasChanges = true;
                changes.append("Member add permission updated. ");
            }
            
            if (request.getAllowMemberEditInfo() != null && 
                request.getAllowMemberEditInfo() != group.isAllowMemberEditInfo()) {
                group.setAllowMemberEditInfo(request.getAllowMemberEditInfo());
                hasChanges = true;
                changes.append("Member edit permission updated. ");
            }
        }
        
        if (!hasChanges) {
            log.info("No changes detected for group {}", request.getGroupId());
            return mapToResponse(group);
        }
        
        // 9. Update timestamp
        group.setUpdatedAt(LocalDateTime.now());
        
        // 10. Save changes
        GroupChat updatedGroup = groupRepository.save(group);
        
        // 11. Notify all members
        notifyGroupUpdate(updatedGroup, request.getUserId(), changes.toString());
        
        log.info("Group {} updated successfully", request.getGroupId());
        
        // 12. Return response
        return mapToResponse(updatedGroup);
    }
    
    private void validateRequest(UpdateGroupRequest request) {
        if (request == null) {
            throw new ValidationException("Update group request cannot be null");
        }
        
        if (request.getGroupId() == null || request.getGroupId().trim().isEmpty()) {
            throw new ValidationException("Group ID is required");
        }
        
        if (request.getUserId() == null || request.getUserId().trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
        
        if (request.getName() != null) {
            if (request.getName().trim().isEmpty()) {
                throw new ValidationException("Group name cannot be empty");
            }
            if (request.getName().length() < 3 || request.getName().length() > 100) {
                throw new ValidationException("Group name must be between 3 and 100 characters");
            }
        }
        
        if (request.getDescription() != null && request.getDescription().length() > 500) {
            throw new ValidationException("Group description cannot exceed 500 characters");
        }
    }
    
    private void notifyGroupUpdate(GroupChat group, String updatedBy, String changes) {
        User updater = userRepository.findById(updatedBy).orElse(null);
        
        var notification = new HashMap<String, Object>();
        notification.put("action", "group_updated");
        notification.put("groupId", group.getId());
        notification.put("conversationId", group.getConversationId());
        notification.put("updatedBy", updatedBy);
        notification.put("updatedByName", updater != null ? updater.getDisplayName() : "Unknown");
        notification.put("changes", changes);
        notification.put("timestamp", LocalDateTime.now());
        
        // Group info for notification
        var groupInfo = new HashMap<String, Object>();
        groupInfo.put("name", group.getName());
        groupInfo.put("description", group.getDescription());
        groupInfo.put("avatar", group.getAvatar());
        notification.put("groupInfo", groupInfo);
        
        // Notify all members
        for (String memberId : group.getMemberIds()) {
            messageQueue.sendToUser(memberId, notification);
        }
    }
    
    private GroupChatResponse mapToResponse(GroupChat group) {
        // Load member details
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