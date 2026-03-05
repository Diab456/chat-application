package com.chatapp.chat_application.shared.validation.validators;

import com.chatapp.chat_application.application.exception.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class GroupChatValidator {
    
    private static final int MIN_GROUP_NAME_LENGTH = 3;
    private static final int MAX_GROUP_NAME_LENGTH = 100;
    private static final int MAX_GROUP_DESCRIPTION_LENGTH = 500;
    private static final int MIN_GROUP_MEMBERS = 2;
    private static final int MAX_GROUP_MEMBERS = 256;
    
    public void validateGroupName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Group name is required");
        }
        
        if (name.length() < MIN_GROUP_NAME_LENGTH) {
            throw new ValidationException("Group name must be at least " + MIN_GROUP_NAME_LENGTH + " characters");
        }
        
        if (name.length() > MAX_GROUP_NAME_LENGTH) {
            throw new ValidationException("Group name cannot exceed " + MAX_GROUP_NAME_LENGTH + " characters");
        }
    }
    
    public void validateGroupDescription(String description) {
        if (description != null && description.length() > MAX_GROUP_DESCRIPTION_LENGTH) {
            throw new ValidationException("Group description cannot exceed " + MAX_GROUP_DESCRIPTION_LENGTH + " characters");
        }
    }
    
    public void validateMemberCount(int memberCount) {
        if (memberCount < MIN_GROUP_MEMBERS) {
            throw new ValidationException("Group must have at least " + MIN_GROUP_MEMBERS + " members");
        }
        
        if (memberCount > MAX_GROUP_MEMBERS) {
            throw new ValidationException("Group cannot have more than " + MAX_GROUP_MEMBERS + " members");
        }
    }
    
    public void validateGroupId(String groupId) {
        if (groupId == null || groupId.trim().isEmpty()) {
            throw new ValidationException("Group ID is required");
        }
    }
    
    public void validateMemberId(String memberId) {
        if (memberId == null || memberId.trim().isEmpty()) {
            throw new ValidationException("Member ID is required");
        }
    }
    
    public void validateAdminId(String adminId) {
        if (adminId == null || adminId.trim().isEmpty()) {
            throw new ValidationException("Admin ID is required");
        }
    }
    
    public boolean isValidGroupName(String name) {
        return name != null && 
               !name.trim().isEmpty() && 
               name.length() >= MIN_GROUP_NAME_LENGTH && 
               name.length() <= MAX_GROUP_NAME_LENGTH;
    }
    
    public boolean isValidMemberCount(int memberCount) {
        return memberCount >= MIN_GROUP_MEMBERS && memberCount <= MAX_GROUP_MEMBERS;
    }
}