package com.chatapp.chat_application.application.usecase.group;

import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.GroupChatRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.GroupChat;
import com.chatapp.chat_application.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

/**
 * LeaveGroupUseCase
 * Allows a member to leave a group chat
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveGroupUseCase {
    
    private final GroupChatRepositoryPort groupRepository;
    private final ConversationRepositoryPort conversationRepository;
    private final MessageRepositoryPort messageRepository;
    private final UserRepositoryPort userRepository;
    private final MessageQueuePort messageQueue;
    
    @Transactional
    public void execute(String groupId, String userId) {
        log.info("User {} leaving group {}", userId, groupId);
        
        validateInput(groupId, userId);
        
        GroupChat group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ValidationException("Group not found"));
        
        Conversation conversation = conversationRepository.findById(group.getConversationId())
                .orElseThrow(() -> new ValidationException("Conversation not found"));
        
        if (!group.isMember(userId)) {
            throw new ValidationException("User is not a member of this group");
        }
        
        if (group.isCreator(userId)) {
            handleCreatorLeaving(group, conversation, userId);
            return;
        }
        
        if (group.isAdmin(userId)) {
            group.demoteFromAdmin(userId, userId);
        }
        
        group.removeMember(userId);
        
        conversation.removeParticipant(userId);
        
        if (group.getMemberCount() == 0) {
            deleteGroup(group, conversation);
            log.info("Group {} deleted (no members remaining)", groupId);
            return;
        }
        
        groupRepository.save(group);
        conversationRepository.save(conversation);
        
        notifyMemberLeft(group, userId);
        
        notifyUserLeftGroup(group, userId);
        
        log.info("User {} left group {} successfully", userId, groupId);
    }
    
    @Transactional
    public void executeWithTransfer(String groupId, String creatorId, String newOwnerId) {
        log.info("User {} leaving group {} and transferring ownership to {}", 
                creatorId, groupId, newOwnerId);
        
        validateInput(groupId, creatorId);
        
        if (newOwnerId == null || newOwnerId.trim().isEmpty()) {
            throw new ValidationException("New owner ID is required");
        }
        
        GroupChat group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ValidationException("Group not found"));
        
        Conversation conversation = conversationRepository.findById(group.getConversationId())
                .orElseThrow(() -> new ValidationException("Conversation not found"));
        
        if (!group.isCreator(creatorId)) {
            throw new ValidationException("Only group creator can transfer ownership");
        }
        
        if (!group.isMember(newOwnerId)) {
            throw new ValidationException("New owner must be a group member");
        }
        
        group.setCreatedBy(newOwnerId);
        
        if (!group.isAdmin(newOwnerId)) {
            group.promoteToAdmin(newOwnerId, creatorId);
        }
        
        group.removeMember(creatorId);
        conversation.removeParticipant(creatorId);
        
        groupRepository.save(group);
        conversationRepository.save(conversation);
        
        notifyOwnershipTransferred(group, creatorId, newOwnerId);
        
        log.info("Ownership transferred from {} to {}", creatorId, newOwnerId);
    }
    
    private void validateInput(String groupId, String userId) {
        if (groupId == null || groupId.trim().isEmpty()) {
            throw new ValidationException("Group ID is required");
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
    }
    
    private void handleCreatorLeaving(GroupChat group, Conversation conversation, String creatorId) {
        log.info("Group creator {} is leaving group {}", creatorId, group.getId());
        
        List<String> otherAdmins = group.getAdminIds().stream()
                .filter(id -> !id.equals(creatorId))
                .toList();
        
        if (!otherAdmins.isEmpty()) {
            String newOwner = otherAdmins.get(0);
            group.setCreatedBy(newOwner);
            group.removeMember(creatorId);
            conversation.removeParticipant(creatorId);
            
            groupRepository.save(group);
            conversationRepository.save(conversation);
            
            notifyOwnershipTransferred(group, creatorId, newOwner);
            log.info("Ownership transferred to admin {}", newOwner);
            return;
        }
        
        List<String> otherMembers = group.getMemberIds().stream()
                .filter(id -> !id.equals(creatorId))
                .toList();
        
        if (!otherMembers.isEmpty()) {
            String newOwner = otherMembers.get(0);
            group.setCreatedBy(newOwner);
            group.promoteToAdmin(newOwner, creatorId);
            group.removeMember(creatorId);
            conversation.removeParticipant(creatorId);
            
            groupRepository.save(group);
            conversationRepository.save(conversation);
            
            notifyOwnershipTransferred(group, creatorId, newOwner);
            log.info("Ownership transferred to member {}", newOwner);
            return;
        }
        
        deleteGroup(group, conversation);
        log.info("Group deleted (creator was last member)");
    }
    
    private void deleteGroup(GroupChat group, Conversation conversation) {
        messageRepository.deleteByConversationId(conversation.getId());
        
        groupRepository.delete(group.getId());
        
        conversationRepository.delete(conversation.getId());
    }
    
    private void notifyMemberLeft(GroupChat group, String userId) {
        User user = userRepository.findById(userId).orElse(null);
        
        var notification = new HashMap<String, Object>();
        notification.put("action", "member_left");
        notification.put("groupId", group.getId());
        notification.put("conversationId", group.getConversationId());
        notification.put("groupName", group.getName());
        notification.put("userId", userId);
        notification.put("userName", user != null ? user.getDisplayName() : "Unknown");
        notification.put("memberCount", group.getMemberCount());
        notification.put("timestamp", LocalDateTime.now());
        
        for (String memberId : group.getMemberIds()) {
            messageQueue.sendToUser(memberId, notification);
        }
    }
    
    private void notifyUserLeftGroup(GroupChat group, String userId) {
        var notification = new HashMap<String, Object>();
        notification.put("action", "you_left_group");
        notification.put("groupId", group.getId());
        notification.put("groupName", group.getName());
        notification.put("timestamp", LocalDateTime.now());
        
        messageQueue.sendToUser(userId, notification);
    }
    
    private void notifyOwnershipTransferred(GroupChat group, String oldOwnerId, String newOwnerId) {
        User oldOwner = userRepository.findById(oldOwnerId).orElse(null);
        User newOwner = userRepository.findById(newOwnerId).orElse(null);
        
        var notification = new HashMap<String, Object>();
        notification.put("action", "ownership_transferred");
        notification.put("groupId", group.getId());
        notification.put("conversationId", group.getConversationId());
        notification.put("groupName", group.getName());
        notification.put("oldOwnerId", oldOwnerId);
        notification.put("oldOwnerName", oldOwner != null ? oldOwner.getDisplayName() : "Unknown");
        notification.put("newOwnerId", newOwnerId);
        notification.put("newOwnerName", newOwner != null ? newOwner.getDisplayName() : "Unknown");
        notification.put("timestamp", LocalDateTime.now());
        
        for (String memberId : group.getMemberIds()) {
            messageQueue.sendToUser(memberId, notification);
        }
        
        messageQueue.sendToUser(oldOwnerId, notification);
    }
}