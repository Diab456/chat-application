package com.chatapp.chat_application.domain.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.ConversationType;
import com.chatapp.chat_application.domain.model.conversation.GroupChat;
import com.chatapp.chat_application.domain.model.message.Message;

@Service
public class ConversationDomainService {
    
    // ========== NEW METHODS FOR TESTS ==========
    
    public Conversation createPrivateConversation(String user1, String user2) {
        List<String> participants = new ArrayList<>();
        participants.add(user1);
        participants.add(user2);
        
        return Conversation.builder()
                .id(UUID.randomUUID().toString())
                .type(ConversationType.PRIVATE)
                .participants(participants)
                .unreadCount(new HashMap<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .archived(false)
                .muted(false)
                .build();
    }
    
    public Conversation createGroupConversation(String groupName, String creatorId, List<String> participants) {
        return Conversation.builder()
                .id(UUID.randomUUID().toString())
                .type(ConversationType.GROUP)
                .groupName(groupName)
                .createdBy(creatorId)
                .participants(new ArrayList<>(participants))
                .unreadCount(new HashMap<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .archived(false)
                .muted(false)
                .build();
    }
    
    public void addParticipant(Conversation conversation, String userId) {
        if (conversation != null && userId != null && !conversation.hasParticipant(userId)) {
            conversation.addParticipant(userId);
        }
    }
    
    public void removeParticipant(Conversation conversation, String userId) {
        if (conversation != null && userId != null && conversation.hasParticipant(userId)) {
            conversation.removeParticipant(userId);
        }
    }
    
    public void archive(Conversation conversation) {
        if (conversation != null) {
            conversation.archive();
        }
    }
    
    public void mute(Conversation conversation) {
        if (conversation != null) {
            conversation.mute();
        }
    }
    
    // ========== EXISTING METHODS ==========
    
    public boolean canCreateConversation(Conversation conversation) {
        if (conversation == null || !conversation.isValid()) {
            return false;
        }
        
        if (conversation.getType() == ConversationType.PRIVATE) {
            return conversation.getParticipantCount() == 2;
        }
        
        return conversation.getType() != ConversationType.GROUP || conversation.getParticipantCount() >= 2;
    }
    
    public boolean canAddParticipant(Conversation conversation, String userId, String addedBy) {
        if (conversation == null || userId == null || addedBy == null) {
            return false;
        }
        
        if (conversation.isPrivateChat()) {
            return false;
        }
        
        if (conversation.hasParticipant(userId)) {
            return false;
        }
        
        return conversation.hasParticipant(addedBy);
    }
    
    public boolean canRemoveParticipant(Conversation conversation, String userId, String removedBy) {
        if (conversation == null || userId == null || removedBy == null) {
            return false;
        }
        
        if (conversation.isPrivateChat()) {
            return false;
        }
        
        if (!conversation.hasParticipant(userId)) {
            return false;
        }
        
        return conversation.getParticipantCount() > 2;
    }
    
    public boolean canArchiveConversation(Conversation conversation, String userId) {
        if (conversation == null || userId == null) {
            return false;
        }
        
        return conversation.hasParticipant(userId);
    }
    
    public boolean canDeleteConversation(Conversation conversation, String userId) {
        if (conversation == null || userId == null) {
            return false;
        }
        
        if (!conversation.hasParticipant(userId)) {
            return false;
        }
        
        if (conversation.isGroupChat()) {
            return conversation.getCreatedBy() != null && 
                   conversation.getCreatedBy().equals(userId);
        }
        
        return true;
    }
    
    public boolean shouldShowTypingIndicator(Conversation conversation) {
        if (conversation == null) {
            return false;
        }
        
        return conversation.isPrivateChat() || 
               (conversation.isGroupChat() && conversation.getParticipantCount() < 10);
    }
    
    public int calculateActivityScore(Conversation conversation, List<Message> recentMessages) {
        if (conversation == null) {
            return 0;
        }
        
        int score = 0;
        
        score += conversation.getParticipantCount() * 10;
        
        if (recentMessages != null) {
            score += recentMessages.size() * 5;
        }
        
        if (!conversation.isMuted()) {
            score += 20;
        }
        
        if (conversation.isArchived()) {
            score -= 50;
        }
        
        return Math.max(0, score);
    }
    
    public boolean requiresNotification(Conversation conversation, String userId) {
        if (conversation == null || userId == null) {
            return false;
        }
        
        return !conversation.isMuted() && !conversation.isArchived() && conversation.hasParticipant(userId);
    }
    
    public boolean canCreateGroup(GroupChat groupChat) {
        if (groupChat == null || !groupChat.isValid()) {
            return false;
        }
        
        if (groupChat.getMemberCount() < 2) {
            return false;
        }
        
        if (groupChat.getName() == null || groupChat.getName().trim().isEmpty()) {
            return false;
        }
        
        return groupChat.isMember(groupChat.getCreatedBy());
    }
    
    public boolean canUpdateGroupInfo(GroupChat groupChat, String userId) {
        if (groupChat == null || userId == null) {
            return false;
        }
        
        return groupChat.canEditGroupInfo(userId);
    }
    
    public boolean canAddGroupMember(GroupChat groupChat, String userId) {
        if (groupChat == null || userId == null) {
            return false;
        }
        
        return groupChat.canAddMembers(userId);
    }
    
    public boolean canRemoveGroupMember(GroupChat groupChat, String removerId, String removedId) {
        if (groupChat == null || removerId == null || removedId == null) {
            return false;
        }
        
        if (groupChat.isCreator(removedId)) {
            return false;
        }
        
        return groupChat.canRemoveMembers(removerId) && groupChat.isMember(removedId);
    }
    
    public List<Conversation> filterByType(List<Conversation> conversations, ConversationType type) {
        if (conversations == null || type == null) {
            return List.of();
        }
        
        return conversations.stream()
                .filter(c -> c.getType() == type)
                .toList();
    }
    
    public List<Conversation> filterActive(List<Conversation> conversations) {
        if (conversations == null) {
            return List.of();
        }
        
        return conversations.stream()
                .filter(c -> !c.isArchived())
                .toList();
    }
    
    public List<Conversation> getUnreadConversations(List<Conversation> conversations, String userId) {
        if (conversations == null || userId == null) {
            return List.of();
        }
        
        return conversations.stream()
                .filter(c -> c.getUnreadCountForUser(userId) > 0)
                .toList();
    }
}