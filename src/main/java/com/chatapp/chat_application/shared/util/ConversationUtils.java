package com.chatapp.chat_application.shared.util;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ConversationUtils {
    
    public static String generateConversationName(List<String> participantNames) {
        if (participantNames == null || participantNames.isEmpty()) {
            return "Unnamed Conversation";
        }
        
        if (participantNames.size() == 1) {
            return participantNames.get(0);
        }
        
        if (participantNames.size() == 2) {
            return String.join(", ", participantNames);
        }
        
        return participantNames.get(0) + " and " + (participantNames.size() - 1) + " others";
    }
    
    public static boolean isGroupConversation(int participantCount) {
        return participantCount > 2;
    }
    
    public static boolean isPrivateConversation(int participantCount) {
        return participantCount == 2;
    }
    
    public static String getConversationTypeDisplay(String type) {
        if (type == null) {
            return "Unknown";
        }
        
        return switch (type.toUpperCase()) {
            case "PRIVATE" -> "Private Chat";
            case "GROUP" -> "Group Chat";
            default -> type;
        };
    }
    
    public static boolean canAddMembers(int currentMemberCount, int maxMembers) {
        return currentMemberCount < maxMembers;
    }
    
    public static int getRemainingMemberSlots(int currentMemberCount, int maxMembers) {
        return Math.max(0, maxMembers - currentMemberCount);
    }
    
    public static boolean isValidParticipantCount(int count, int minParticipants, int maxParticipants) {
        return count >= minParticipants && count <= maxParticipants;
    }
    
    public static String formatParticipantCount(int count) {
        if (count == 1) {
            return "1 participant";
        }
        return count + " participants";
    }
    
    public static String formatMemberCount(int count) {
        if (count == 1) {
            return "1 member";
        }
        return count + " members";
    }
}