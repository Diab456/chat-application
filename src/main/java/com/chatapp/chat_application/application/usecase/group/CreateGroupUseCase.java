package com.chatapp.chat_application.application.usecase.group;

import com.chatapp.chat_application.application.dto.request.group.CreateGroupRequest;
import com.chatapp.chat_application.application.dto.response.group.GroupChatResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.GroupChatRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.exception.UserNotFoundException;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.ConversationType;
import com.chatapp.chat_application.domain.model.conversation.GroupChat;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.service.ConversationDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CreateGroupUseCase
 * Handles group chat creation with complete validation and setup
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreateGroupUseCase {
    
    private final GroupChatRepositoryPort groupRepository;
    private final ConversationRepositoryPort conversationRepository;
    private final UserRepositoryPort userRepository;
    private final MessageQueuePort messageQueue;
    private final ConversationDomainService conversationDomainService;
    
    @Transactional
    public GroupChatResponse execute(CreateGroupRequest request) {
        log.info("Creating group '{}' by user {}", request.getName(), request.getCreatorId());
        
        validateRequest(request);
        
        User creator = userRepository.findById(request.getCreatorId())
                .orElseThrow(() -> UserNotFoundException.byId(request.getCreatorId()));
        
        List<User> members = verifyMembersExist(request.getMemberIds());
        
        Set<String> memberIdsSet = new HashSet<>(Arrays.asList(request.getMemberIds()));
        memberIdsSet.add(request.getCreatorId());
        List<String> allMemberIds = new ArrayList<>(memberIdsSet);
        
        Conversation conversation = buildConversation(allMemberIds, request.getCreatorId());
        
        if (!conversationDomainService.canCreateConversation(conversation)) {
            throw new ValidationException("Conversation validation failed");
        }
        
        Conversation savedConversation = conversationRepository.save(conversation);
        
        GroupChat groupChat = buildGroupChat(savedConversation.getId(), request);
        
        if (!conversationDomainService.canCreateGroup(groupChat)) {
            throw new ValidationException("Group validation failed");
        }
        
        GroupChat savedGroup = groupRepository.save(groupChat);
        
        notifyGroupCreation(savedGroup, allMemberIds, creator);
        
        log.info("Group created successfully with ID: {}", savedGroup.getId());
        
        return mapToResponse(savedGroup, members, creator);
    }
    
    private void validateRequest(CreateGroupRequest request) {
        if (request == null) {
            throw new ValidationException("Create group request cannot be null");
        }
        
        if (request.getCreatorId() == null || request.getCreatorId().trim().isEmpty()) {
            throw new ValidationException("Creator ID is required");
        }
        
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new ValidationException("Group name is required");
        }
        
        if (request.getName().length() < 3 || request.getName().length() > 100) {
            throw new ValidationException("Group name must be between 3 and 100 characters");
        }
        
        if (request.getMemberIds() == null || request.getMemberIds().length < 1) {
            throw new ValidationException("At least 1 member is required (in addition to creator)");
        }
        
        if (request.getMemberIds().length > 255) {
            throw new ValidationException("Maximum 256 members allowed (including creator)");
        }
        
        if (request.getDescription() != null && request.getDescription().length() > 500) {
            throw new ValidationException("Group description cannot exceed 500 characters");
        }
    }
    
    private List<User> verifyMembersExist(String[] memberIds) {
        List<String> memberIdList = Arrays.asList(memberIds);
        List<User> users = userRepository.findByIds(memberIdList);
        
        if (users.size() != memberIds.length) {
            Set<String> foundIds = users.stream().map(User::getId).collect(Collectors.toSet());
            List<String> missingIds = memberIdList.stream()
                    .filter(id -> !foundIds.contains(id))
                    .collect(Collectors.toList());
            throw new ValidationException("Users not found: " + String.join(", ", missingIds));
        }
        
        return users;
    }
    
    private Conversation buildConversation(List<String> memberIds, String creatorId) {
        Map<String, Integer> unreadCount = new HashMap<>();
        for (String memberId : memberIds) {
            unreadCount.put(memberId, 0);
        }
        
        return Conversation.builder()
                .type(ConversationType.GROUP)
                .participants(memberIds)
                .unreadCount(unreadCount)
                .createdBy(creatorId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .archived(false)
                .muted(false)
                .build();
    }
    
    private GroupChat buildGroupChat(String conversationId, CreateGroupRequest request) {
        Set<String> memberIdsSet = new HashSet<>(Arrays.asList(request.getMemberIds()));
        memberIdsSet.add(request.getCreatorId());
        
        Map<String, LocalDateTime> joinedAt = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        for (String memberId : memberIdsSet) {
            joinedAt.put(memberId, now);
        }
        
        List<String> adminIds = new ArrayList<>();
        adminIds.add(request.getCreatorId());
        
        boolean allowMemberAddOthers = Boolean.TRUE.equals(request.getAllowMemberAddOthers());
        boolean allowMemberEditInfo = Boolean.TRUE.equals(request.getAllowMemberEditInfo());
        
        return GroupChat.builder()
                .conversationId(conversationId)
                .name(request.getName())
                .description(request.getDescription())
                .avatar(request.getAvatar())
                .createdBy(request.getCreatorId())
                .memberIds(new ArrayList<>(memberIdsSet))
                .adminIds(adminIds)
                .joinedAt(joinedAt)
                .maxMembers(256)
                .allowMemberAddOthers(allowMemberAddOthers)
                .allowMemberEditInfo(allowMemberEditInfo)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }
    
    private void notifyGroupCreation(GroupChat group, List<String> memberIds, User creator) {
        var notification = new HashMap<String, Object>();
        notification.put("action", "group_created");
        notification.put("groupId", group.getId());
        notification.put("groupName", group.getName());
        notification.put("conversationId", group.getConversationId());
        notification.put("creatorId", creator.getId());
        notification.put("creatorName", creator.getDisplayName());
        notification.put("memberCount", memberIds.size());
        notification.put("timestamp", LocalDateTime.now());
        
        for (String memberId : memberIds) {
            if (!memberId.equals(creator.getId())) {
                messageQueue.sendToUser(memberId, notification);
            }
        }
    }
    
    private GroupChatResponse mapToResponse(GroupChat group, List<User> members, User creator) {
        List<GroupChatResponse.MemberInfo> memberInfos = new ArrayList<>();
        
        memberInfos.add(GroupChatResponse.MemberInfo.builder()
                .id(creator.getId())
                .username(creator.getUsername())
                .displayName(creator.getDisplayName())
                .avatar(creator.getAvatar())
                .status(creator.getStatus().name())
                .isAdmin(true)
                .isCreator(true)
                .joinedAt(group.getMemberJoinedAt(creator.getId()))
                .build());
        
        for (User member : members) {
            if (!member.getId().equals(creator.getId())) {
                memberInfos.add(GroupChatResponse.MemberInfo.builder()
                        .id(member.getId())
                        .username(member.getUsername())
                        .displayName(member.getDisplayName())
                        .avatar(member.getAvatar())
                        .status(member.getStatus().name())
                        .isAdmin(group.isAdmin(member.getId()))
                        .isCreator(false)
                        .joinedAt(group.getMemberJoinedAt(member.getId()))
                        .build());
            }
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