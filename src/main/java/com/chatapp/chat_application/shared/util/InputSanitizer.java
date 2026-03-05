package com.chatapp.chat_application.shared.util;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.owasp.encoder.Encode;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class InputSanitizer {
    
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        "('.+--)|(--)|(;)|(\\|\\|)|(\\*)|(<)|(>)|(\\^)|(\\[)|(\\])|(\\{)|(})",
        Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern XSS_PATTERN = Pattern.compile(
        "<script[^>]*>.*?</script>|javascript:|onerror=|onload=|eval\\(|expression\\(",
        Pattern.CASE_INSENSITIVE
    );
    
    /**
     * Sanitizes HTML content to prevent XSS attacks
     */
    public String sanitizeHtml(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        // Remove all HTML tags except safe ones
        return Jsoup.clean(input, Safelist.basic());
    }
    
    /**
     * Sanitizes input for use in HTML context
     */
    public String sanitizeForHtml(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        return Encode.forHtml(input);
    }
    
    /**
     * Sanitizes input for use in JavaScript context
     */
    public String sanitizeForJavaScript(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        return Encode.forJavaScript(input);
    }
    
    /**
     * Removes potential SQL injection patterns
     */
    public String sanitizeForSql(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        // Remove dangerous characters
        return SQL_INJECTION_PATTERN.matcher(input).replaceAll("");
    }
    
    /**
     * Validates and sanitizes user input
     */
    public String sanitizeUserInput(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        // Remove XSS patterns
        String sanitized = XSS_PATTERN.matcher(input).replaceAll("");
        
        // Clean HTML
        sanitized = Jsoup.clean(sanitized, Safelist.none());
        
        // Trim and normalize whitespace
        sanitized = sanitized.trim().replaceAll("\\s+", " ");
        
        return sanitized;
    }
    
    /**
     * Sanitizes message content
     */
    public String sanitizeMessageContent(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        
        // Allow basic formatting but remove scripts
        return Jsoup.clean(content, Safelist.basicWithImages());
    }
    
    /**
     * Validates filename to prevent directory traversal
     */
    public String sanitizeFilename(String filename) {
        if (filename == null || filename.isEmpty()) {
            return filename;
        }
        
        // Remove path separators and special characters
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_")
                      .replaceAll("\\.\\.", "")
                      .replaceAll("/", "")
                      .replaceAll("\\\\", "");
    }
    
    /**
     * Validates email format
     */
    public boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        
        Pattern emailPattern = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        );
        
        return emailPattern.matcher(email).matches();
    }
    
    /**
     * Checks if input contains potential malicious content
     */
    public boolean containsMaliciousContent(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        
        return XSS_PATTERN.matcher(input).find() || 
               SQL_INJECTION_PATTERN.matcher(input).find();
    }
}