package com.chatapp.chat_application.domain.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.model.user.UserStatus;

@Service
public class UserDomainService {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_]{3,20}$"
    );
    
    public User createUser(String username, String email, String encodedPassword) {
        return User.builder()
                .id(UUID.randomUUID().toString())
                .username(username)
                .email(email)
                .password(encodedPassword)
                .status(UserStatus.OFFLINE)
                .createdAt(LocalDateTime.now())
                .build();
    }
    
    public void updateStatus(User user, UserStatus status) {
        if (user != null && status != null) {
            user.updateStatus(status);
        }
    }
    
    public void updateLastSeen(User user) {
        if (user != null) {
            user.setLastSeen(LocalDateTime.now());
        }
    }
    
    public void updateProfile(User user, String displayName, String avatar) {
        if (user != null) {
            if (displayName != null && !displayName.trim().isEmpty()) {
                user.setDisplayName(displayName);
            }
            if (avatar != null && !avatar.trim().isEmpty()) {
                user.setAvatar(avatar);
            }
        }
    }
    
    public boolean isOnline(User user) {
        return user != null && user.isOnline();
    }
    
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    public boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username.trim()).matches();
    }
    
    public boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasUpperCase = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLowerCase = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(ch -> "!@#$%^&*()_+-=[]{}|;:,.<>?".indexOf(ch) >= 0);
        
        return hasUpperCase && hasLowerCase && hasDigit && hasSpecial;
    }
    
    public boolean canRegister(User user) {
        if (user == null || !user.isValid()) {
            return false;
        }
        
        if (!isValidEmail(user.getEmail())) {
            return false;
        }
        
        return isValidUsername(user.getUsername());
    }
    
    public boolean canUpdateProfile(User user, String displayName) {
        if (user == null) {
            return false;
        }
        
        return displayName == null || (displayName.length() >= 2 && displayName.length() <= 50);
    }
    
    public boolean isUserActive(User user) {
        if (user == null) {
            return false;
        }
        
        if (user.isOnline()) {
            return true;
        }
        
        if (user.getLastSeen() != null) {
            LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
            return user.getLastSeen().isAfter(fiveMinutesAgo);
        }
        
        return false;
    }
    
    public boolean shouldMarkAsAway(User user, int inactiveMinutes) {
        if (user == null || !user.isOnline() || user.getLastSeen() == null) {
            return false;
        }
        
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(inactiveMinutes);
        return user.getLastSeen().isBefore(threshold);
    }
    
    public boolean shouldMarkAsOffline(User user, int offlineMinutes) {
        if (user == null) {
            return false;
        }
        
        if (user.getLastSeen() == null) {
            return true;
        }
        
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(offlineMinutes);
        return user.getLastSeen().isBefore(threshold);
    }
    
    public double calculateOnlinePercentage(User user, List<LocalDateTime> onlinePeriods) {
        if (user == null || onlinePeriods == null || onlinePeriods.isEmpty()) {
            return 0.0;
        }
        
        int totalMinutesIn24Hours = 24 * 60;
        int estimatedOnlineMinutes = onlinePeriods.size() * 5;
        
        return Math.min(100.0, (estimatedOnlineMinutes * 100.0) / totalMinutesIn24Hours);
    }
    
    public UserStatus determineStatus(User user) {
        if (user == null || user.getLastSeen() == null) {
            return UserStatus.OFFLINE;
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastSeen = user.getLastSeen();
        
        if (lastSeen.isAfter(now.minusMinutes(2))) {
            return UserStatus.ONLINE;
        }
        
        if (lastSeen.isAfter(now.minusMinutes(15))) {
            return UserStatus.AWAY;
        }
        
        return UserStatus.OFFLINE;
    }
    
    public List<User> filterOnlineUsers(List<User> users) {
        if (users == null) {
            return List.of();
        }
        
        return users.stream()
                .filter(User::isOnline)
                .toList();
    }
    
    public List<User> filterByStatus(List<User> users, UserStatus status) {
        if (users == null || status == null) {
            return List.of();
        }
        
        return users.stream()
                .filter(u -> u.getStatus() == status)
                .toList();
    }
    
    public List<User> searchUsers(List<User> users, String query) {
        if (users == null || query == null || query.trim().isEmpty()) {
            return List.of();
        }
        
        String lowerQuery = query.toLowerCase().trim();
        
        return users.stream()
                .filter(u -> 
                    u.getUsername().toLowerCase().contains(lowerQuery) ||
                    (u.getDisplayName() != null && u.getDisplayName().toLowerCase().contains(lowerQuery))
                )
                .toList();
    }
    
    public boolean isUsernameFormatValid(String username) {
        return isValidUsername(username);
    }
    
    public String generateUsernameSuggestion(String email) {
        if (email == null || !email.contains("@")) {
            return "user" + System.currentTimeMillis();
        }
        
        String localPart = email.substring(0, email.indexOf("@"));
        String sanitized = localPart.replaceAll("[^a-zA-Z0-9_]", "");
        
        if (sanitized.length() < 3) {
            sanitized = "user" + sanitized;
        }
        
        if (sanitized.length() > 20) {
            sanitized = sanitized.substring(0, 20);
        }
        
        return sanitized.toLowerCase();
    }
    
    public boolean isValidAvatarUrl(String avatarUrl) {
        if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
            return true;
        }
        
        return avatarUrl.startsWith("http://") || avatarUrl.startsWith("https://");
    }
    
    public boolean canSendMessageTo(User sender, User recipient) {
        if (sender == null || recipient == null) {
            return false;
        }
        
        return !sender.getId().equals(recipient.getId());
    }
}