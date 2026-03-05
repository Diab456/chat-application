package com.chatapp.chat_application.shared.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class MessageUtils {
    
    private static final int MAX_PREVIEW_LENGTH = 100;
    private static final Pattern URL_PATTERN = Pattern.compile(
        "https?://[\\w\\-]+(\\.[\\w\\-]+)+[/#?]?.*"
    );
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"
    );
    private static final Pattern MENTION_PATTERN = Pattern.compile(
        "@[a-zA-Z0-9_]+"
    );
    
    public static String getMessagePreview(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        
        String preview = content.trim();
        if (preview.length() > MAX_PREVIEW_LENGTH) {
            preview = preview.substring(0, MAX_PREVIEW_LENGTH) + "...";
        }
        
        return preview;
    }
    
    public static boolean containsUrl(String content) {
        if (content == null || content.isEmpty()) {
            return false;
        }
        
        return URL_PATTERN.matcher(content).find();
    }
    
    public static boolean containsEmail(String content) {
        if (content == null || content.isEmpty()) {
            return false;
        }
        
        return EMAIL_PATTERN.matcher(content).find();
    }
    
    public static boolean containsMention(String content) {
        if (content == null || content.isEmpty()) {
            return false;
        }
        
        return MENTION_PATTERN.matcher(content).find();
    }
    
    public static String sanitizeContent(String content) {
        if (content == null) {
            return "";
        }
        
        return content.trim()
                .replaceAll("<script[^>]*>.*?</script>", "")
                .replaceAll("<iframe[^>]*>.*?</iframe>", "")
                .replaceAll("javascript:", "");
    }
    
    public static boolean isEmptyOrWhitespace(String content) {
        return content == null || content.trim().isEmpty();
    }
    
    public static int countWords(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        
        String[] words = content.trim().split("\\s+");
        return words.length;
    }
    
    public static String truncate(String content, int maxLength) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        
        if (content.length() <= maxLength) {
            return content;
        }
        
        return content.substring(0, maxLength) + "...";
    }
}