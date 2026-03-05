package com.chatapp.chat_application.domain.model.conversation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * GroupChat Domain Model
 * Represents a group chat with additional group-specific features
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupChat {
    
    private String id;
    private String conversationId;
    private String name;
    private String description;
    private String avatar;
    private String createdBy;
    private List<String> adminIds;
    private List<String> memberIds;
    private Map<String, LocalDateTime> joinedAt;
    private int maxMembers;
    private boolean allowMemberAddOthers;
    private boolean allowMemberEditInfo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Business Logic Methods
    
    /**
     * Adds a member to the group
     */
    public void addMember(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        
        if (this.memberIds == null) {
            this.memberIds = new ArrayList<>();
        }
        
        if (this.memberIds.contains(userId)) {
            throw new IllegalStateException("User is already a member of this group");
        }
        
        if (this.maxMembers > 0 && this.memberIds.size() >= this.maxMembers) {
            throw new IllegalStateException("Group has reached maximum member limit");
        }
        
        this.memberIds.add(userId);
        
        if (this.joinedAt == null) {
            this.joinedAt = new HashMap<>();
        }
        this.joinedAt.put(userId, LocalDateTime.now());
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Removes a member from the group
     */
    public void removeMember(String userId) {
        if (this.memberIds != null) {
            this.memberIds.remove(userId);
            if (this.adminIds != null) {
                this.adminIds.remove(userId);
            }
            if (this.joinedAt != null) {
                this.joinedAt.remove(userId);
            }
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    /**
     * Promotes a member to admin
     */
    public void promoteToAdmin(String userId, String promoterId) {
        if (!isAdmin(promoterId) && !isCreator(promoterId)) {
            throw new IllegalStateException("Only admins can promote members");
        }
        
        if (!isMember(userId)) {
            throw new IllegalStateException("User must be a member to be promoted");
        }
        
        if (this.adminIds == null) {
            this.adminIds = new ArrayList<>();
        }
        
        if (!this.adminIds.contains(userId)) {
            this.adminIds.add(userId);
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    /**
     * Demotes an admin to regular member
     */
    public void demoteFromAdmin(String userId, String demoterId) {
        if (!isAdmin(demoterId) && !isCreator(demoterId)) {
            throw new IllegalStateException("Only admins can demote other admins");
        }
        
        if (isCreator(userId)) {
            throw new IllegalStateException("Cannot demote the group creator");
        }
        
        if (this.adminIds != null) {
            this.adminIds.remove(userId);
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    /**
     * Checks if a user is a member
     */
    public boolean isMember(String userId) {
        return this.memberIds != null && this.memberIds.contains(userId);
    }
    
    /**
     * Checks if a user is an admin
     */
    public boolean isAdmin(String userId) {
        return this.adminIds != null && this.adminIds.contains(userId);
    }
    
    /**
     * Checks if a user is the creator
     */
    public boolean isCreator(String userId) {
        return Objects.equals(this.createdBy, userId);
    }
    
    /**
     * Checks if a user can add members
     */
    public boolean canAddMembers(String userId) {
        return isAdmin(userId) || isCreator(userId) || this.allowMemberAddOthers;
    }
    
    /**
     * Checks if a user can edit group info
     */
    public boolean canEditGroupInfo(String userId) {
        return isAdmin(userId) || isCreator(userId) || this.allowMemberEditInfo;
    }
    
    /**
     * Checks if a user can remove members
     */
    public boolean canRemoveMembers(String userId) {
        return isAdmin(userId) || isCreator(userId);
    }
    
    /**
     * Updates group information
     */
    public void updateInfo(String userId, String name, String description, String avatar) {
        if (!canEditGroupInfo(userId)) {
            throw new IllegalStateException("User does not have permission to edit group info");
        }
        
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        }
        if (description != null) {
            this.description = description;
        }
        if (avatar != null && !avatar.trim().isEmpty()) {
            this.avatar = avatar;
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Gets the number of members
     */
    public int getMemberCount() {
        return this.memberIds != null ? this.memberIds.size() : 0;
    }
    
    /**
     * Gets the number of admins
     */
    public int getAdminCount() {
        return this.adminIds != null ? this.adminIds.size() : 0;
    }
    
    /**
     * Gets when a user joined the group
     */
    public LocalDateTime getMemberJoinedAt(String userId) {
        if (this.joinedAt != null) {
            return this.joinedAt.get(userId);
        }
        return null;
    }
    
    /**
     * Updates group settings
     */
    public void updateSettings(String userId, Boolean allowMemberAddOthers, 
                               Boolean allowMemberEditInfo, Integer maxMembers) {
        if (!isAdmin(userId) && !isCreator(userId)) {
            throw new IllegalStateException("Only admins can update group settings");
        }
        
        if (allowMemberAddOthers != null) {
            this.allowMemberAddOthers = allowMemberAddOthers;
        }
        if (allowMemberEditInfo != null) {
            this.allowMemberEditInfo = allowMemberEditInfo;
        }
        if (maxMembers != null && maxMembers > 0) {
            this.maxMembers = maxMembers;
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Validates group chat data
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty()
                && conversationId != null && !conversationId.trim().isEmpty()
                && createdBy != null && !createdBy.trim().isEmpty()
                && memberIds != null && !memberIds.isEmpty();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GroupChat groupChat = (GroupChat) o;
        return Objects.equals(id, groupChat.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}