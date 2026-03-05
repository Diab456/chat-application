package com.chatapp.chat_application.application.usecase.group;

import com.chatapp.chat_application.application.dto.response.group.GroupChatResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.GroupChatRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.exception.UserNotFoundException;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class AddMemberUseCase {
    
    private final GroupChatRepositoryPort groupRepository;
    private final ConversationRepositoryPort conversationRepository;
    private final UserRepositoryPort userRepository;
    private final MessageQueuePort messageQueue;
    private final ConversationDomainService conversationDomainService;
    
    @Transactional
    public GroupChatResponse execute(String groupId, String adderId, String newMemberId) {
        log.info("Adding member {} to group {} by user {}", newMemberId, groupId, adderId);
        
        validateInput(groupId, adderId, newMemberId);
        
        GroupChat group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ValidationException("Group not found"));
        
        Conversation conversation = conversationRepository.findById(group.getConversationId())
                .orElseThrow(() -> new ValidationException("Conversation not found"));
        
        if (!conversationDomainService.canAddGroupMember(group, adderId)) {
            throw new ValidationException("User does not have permission to add members");
        }
        
        User newMember = userRepository.findById(newMemberId)
                .orElseThrow(() -> UserNotFoundException.byId(newMemberId));
        
        if (group.isMember(newMemberId)) {
            throw new ValidationException("User is already a member of this group");
        }
        
        if (group.getMemberCount() >= group.getMaxMembers()) {
            throw new ValidationException("Group has reached maximum member limit");
        }
        
        group.addMember(newMemberId);
        conversation.addParticipant(newMemberId);
        
        groupRepository.save(group);
        conversationRepository.save(conversation);
        
        notifyMemberAdded(group, adderId, newMember);
        
        log.info("Member {} added to group {} successfully", newMemberId, groupId);
        
        return mapToResponse(group);
    }
    
    @Transactional
    public GroupChatResponse executeBatch(String groupId, String adderId, List<String> newMemberIds) {
        log.info("Adding {} members to group {} by user {}", newMemberIds.size(), groupId, adderId);
        
        if (newMemberIds.isEmpty()) {
            throw new ValidationException("Member list cannot be empty");
        }
        
        if (newMemberIds.size() > 50) {
            throw new ValidationException("Cannot add more than 50 members at once");
        }
        
        GroupChat group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ValidationException("Group not found"));
        
        Conversation conversation = conversationRepository.findById(group.getConversationId())
                .orElseThrow(() -> new ValidationException("Conversation not found"));
        
        if (!conversationDomainService.canAddGroupMember(group, adderId)) {
            throw new ValidationException("User does not have permission to add members");
        }
        
        List<User> newMembers = userRepository.findByIds(newMemberIds);
        if (newMembers.size() != newMemberIds.size()) {
            throw new ValidationException("Some users do not exist");
        }
        
        int addedCount = 0;
        for (String memberId : newMemberIds) {
            if (!group.isMember(memberId) && group.getMemberCount() < group.getMaxMembers()) {
                group.addMember(memberId);
                conversation.addParticipant(memberId);
                addedCount++;
            }
        }
        
        groupRepository.save(group);
        conversationRepository.save(conversation);
        
        notifyBatchMembersAdded(group, adderId, addedCount);
        
        log.info("Added {} members to group {}", addedCount, groupId);
        
        return mapToResponse(group);
    }
    
    private void validateInput(String groupId, String adderId, String newMemberId) {
        if (groupId == null || groupId.trim().isEmpty()) {
            throw new ValidationException("Group ID is required");
        }
        
        if (adderId == null || adderId.trim().isEmpty()) {
            throw new ValidationException("Adder ID is required");
        }
        
        if (newMemberId == null || newMemberId.trim().isEmpty()) {
            throw new ValidationException("New member ID is required");
        }
        
        if (adderId.equals(newMemberId)) {
            throw new ValidationException("Cannot add yourself to the group (you're already a member)");
        }
    }
    
    private void notifyMemberAdded(GroupChat group, String adderId, User newMember) {
        User adder = userRepository.findById(adderId).orElse(null);
        
        var notification = new HashMap<String, Object>();
        notification.put("action", "member_added");
        notification.put("groupId", group.getId());
        notification.put("conversationId", group.getConversationId());
        notification.put("groupName", group.getName());
        notification.put("addedBy", adderId);
        notification.put("addedByName", adder != null ? adder.getDisplayName() : "Unknown");
        notification.put("newMemberId", newMember.getId());
        notification.put("newMemberName", newMember.getDisplayName());
        notification.put("memberCount", group.getMemberCount());
        notification.put("timestamp", LocalDateTime.now());
        
        for (String memberId : group.getMemberIds()) {
            messageQueue.sendToUser(memberId, notification);
        }
    }
    
    private void notifyBatchMembersAdded(GroupChat group, String adderId, int addedCount) {
        User adder = userRepository.findById(adderId).orElse(null);
        
        var notification = new HashMap<String, Object>();
        notification.put("action", "members_added_batch");
        notification.put("groupId", group.getId());
        notification.put("conversationId", group.getConversationId());
        notification.put("addedBy", adderId);
        notification.put("addedByName", adder != null ? adder.getDisplayName() : "Unknown");
        notification.put("addedCount", addedCount);
        notification.put("memberCount", group.getMemberCount());
        notification.put("timestamp", LocalDateTime.now());
        
        for (String memberId : group.getMemberIds()) {
            messageQueue.sendToUser(memberId, notification);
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