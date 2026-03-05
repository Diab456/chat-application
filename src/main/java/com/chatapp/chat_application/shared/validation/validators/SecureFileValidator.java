package com.chatapp.chat_application.shared.validation.validators;

import com.chatapp.chat_application.application.exception.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class SecureFileValidator {
    
    // Magic numbers for file type detection
    private static final Map<String, byte[]> MAGIC_NUMBERS = new HashMap<>();
    
    static {
        // Images
        MAGIC_NUMBERS.put("jpg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
        MAGIC_NUMBERS.put("png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47});
        MAGIC_NUMBERS.put("gif", new byte[]{0x47, 0x49, 0x46, 0x38});
        MAGIC_NUMBERS.put("bmp", new byte[]{0x42, 0x4D});
        
        // Documents
        MAGIC_NUMBERS.put("pdf", new byte[]{0x25, 0x50, 0x44, 0x46});
        MAGIC_NUMBERS.put("zip", new byte[]{0x50, 0x4B, 0x03, 0x04});
        
        // Videos
        MAGIC_NUMBERS.put("mp4", new byte[]{0x00, 0x00, 0x00, 0x18, 0x66, 0x74, 0x79, 0x70});
        
        // Audio
        MAGIC_NUMBERS.put("mp3", new byte[]{(byte) 0xFF, (byte) 0xFB});
        MAGIC_NUMBERS.put("wav", new byte[]{0x52, 0x49, 0x46, 0x46});
    }
    
    private static final List<String> DANGEROUS_EXTENSIONS = Arrays.asList(
        "exe", "bat", "cmd", "sh", "jar", "apk", "com", "dll", "sys", "scr",
        "vbs", "ps1", "app", "deb", "rpm", "dmg", "pkg", "msi"
    );
    
    /**
     * Validates file using magic numbers
     */
    public void validateFileType(byte[] fileData, String fileName) {
        if (fileData == null || fileData.length == 0) {
            throw new ValidationException("File data is required");
        }
        
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new ValidationException("File name is required");
        }
        
        String extension = getFileExtension(fileName).toLowerCase();
        
        // Check if extension is dangerous
        if (DANGEROUS_EXTENSIONS.contains(extension)) {
            throw new ValidationException("File type is not allowed for security reasons");
        }
        
        // Validate magic numbers
        String detectedType = detectFileType(fileData);
        if (detectedType == null) {
            throw new ValidationException("Unable to detect file type - file may be corrupted");
        }
        
        // Verify extension matches magic number
        if (!detectedType.equals(extension)) {
            log.warn("File extension mismatch: claimed={}, actual={}", extension, detectedType);
            throw new ValidationException("File extension does not match file content");
        }
    }
    
    /**
     * Detects file type by magic numbers
     */
    public String detectFileType(byte[] fileData) {
        if (fileData == null || fileData.length < 8) {
            return null;
        }
        
        for (Map.Entry<String, byte[]> entry : MAGIC_NUMBERS.entrySet()) {
            byte[] magicNumber = entry.getValue();
            if (fileData.length >= magicNumber.length) {
                boolean matches = true;
                for (int i = 0; i < magicNumber.length; i++) {
                    if (fileData[i] != magicNumber[i]) {
                        matches = false;
                        break;
                    }
                }
                if (matches) {
                    return entry.getKey();
                }
            }
        }
        
        return null;
    }
    
    /**
     * Validates image dimensions to prevent zip bombs
     */
    public void validateImageDimensions(int width, int height, long fileSize) {
        // Check for unreasonable dimensions
        if (width <= 0 || height <= 0) {
            throw new ValidationException("Invalid image dimensions");
        }
        
        if (width > 10000 || height > 10000) {
            throw new ValidationException("Image dimensions too large");
        }
        
        // Check for zip bomb (compressed size much smaller than decompressed)
        long expectedSize = (long) width * height * 4; // 4 bytes per pixel (RGBA)
        if (expectedSize > fileSize * 1000) {
            throw new ValidationException("Suspicious compression ratio - possible zip bomb");
        }
    }
    
    /**
     * Scans file for malicious content patterns
     */
    public void scanForMaliciousContent(byte[] fileData) {
        String content = new String(fileData);
        
        // Check for embedded scripts
        if (content.contains("<script") || content.contains("javascript:") ||
            content.contains("onerror=") || content.contains("onload=")) {
            throw new ValidationException("File contains potentially malicious script");
        }
        
        // Check for PHP code
        if (content.contains("<?php") || content.contains("<?=")) {
            throw new ValidationException("File contains PHP code");
        }
        
        // Check for SQL injection patterns
        if (content.matches("(?i).*(DROP|DELETE|INSERT|UPDATE|SELECT).*TABLE.*")) {
            throw new ValidationException("File contains suspicious SQL patterns");
        }
    }
    
    /**
     * Validates file size with type-specific limits
     */
    public void validateFileSize(long fileSize, String fileType) {
        Map<String, Long> sizeLimit = Map.of(
            "jpg", 10L * 1024 * 1024,      // 10 MB
            "png", 10L * 1024 * 1024,      // 10 MB
            "pdf", 20L * 1024 * 1024,      // 20 MB
            "mp4", 100L * 1024 * 1024,     // 100 MB
            "mp3", 20L * 1024 * 1024       // 20 MB
        );
        
        Long maxSize = sizeLimit.getOrDefault(fileType, 50L * 1024 * 1024);
        
        if (fileSize > maxSize) {
            throw new ValidationException(
                String.format("File size exceeds maximum limit of %d MB for %s files",
                    maxSize / (1024 * 1024), fileType)
            );
        }
    }
    
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
}