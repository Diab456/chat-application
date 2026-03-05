package com.chatapp.chat_application.shared.validation.validators;

import com.chatapp.chat_application.application.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class FileValidator {
    
    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024;
    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024;
    private static final long MAX_VIDEO_SIZE = 100 * 1024 * 1024;
    
    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList(
        "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );
    
    private static final List<String> ALLOWED_VIDEO_EXTENSIONS = Arrays.asList(
        "mp4", "avi", "mov", "wmv", "flv", "mkv"
    );
    
    private static final List<String> ALLOWED_AUDIO_EXTENSIONS = Arrays.asList(
        "mp3", "wav", "ogg", "m4a", "flac"
    );
    
    private static final List<String> ALLOWED_DOCUMENT_EXTENSIONS = Arrays.asList(
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt"
    );
    
    private static final List<String> BLOCKED_EXTENSIONS = Arrays.asList(
        "exe", "bat", "cmd", "sh", "jar", "apk", "com", "dll", "sys", "scr"
    );
    
    public void validateFile(byte[] fileData, String fileName) {
        if (fileData == null || fileData.length == 0) {
            throw new ValidationException("File data is required");
        }
        
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new ValidationException("File name is required");
        }
        
        if (fileData.length > MAX_FILE_SIZE) {
            throw new ValidationException("File size exceeds maximum allowed size of 50MB");
        }
        
        validateFileExtension(fileName);
    }
    
    public void validateImageFile(byte[] fileData, String fileName) {
        validateFile(fileData, fileName);
        
        String extension = getFileExtension(fileName).toLowerCase();
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new ValidationException("Invalid image file type. Allowed types: " + ALLOWED_IMAGE_EXTENSIONS);
        }
        
        if (fileData.length > MAX_IMAGE_SIZE) {
            throw new ValidationException("Image size exceeds maximum allowed size of 10MB");
        }
    }
    
    public void validateVideoFile(byte[] fileData, String fileName) {
        validateFile(fileData, fileName);
        
        String extension = getFileExtension(fileName).toLowerCase();
        if (!ALLOWED_VIDEO_EXTENSIONS.contains(extension)) {
            throw new ValidationException("Invalid video file type. Allowed types: " + ALLOWED_VIDEO_EXTENSIONS);
        }
        
        if (fileData.length > MAX_VIDEO_SIZE) {
            throw new ValidationException("Video size exceeds maximum allowed size of 100MB");
        }
    }
    
    public void validateFileExtension(String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        
        if (BLOCKED_EXTENSIONS.contains(extension)) {
            throw new ValidationException("File type is not allowed for security reasons");
        }
    }
    
    public boolean isValidFileSize(long fileSize) {
        return fileSize > 0 && fileSize <= MAX_FILE_SIZE;
    }
    
    public boolean isImageFile(String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        return ALLOWED_IMAGE_EXTENSIONS.contains(extension);
    }
    
    public boolean isVideoFile(String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        return ALLOWED_VIDEO_EXTENSIONS.contains(extension);
    }
    
    public boolean isAudioFile(String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        return ALLOWED_AUDIO_EXTENSIONS.contains(extension);
    }
    
    public boolean isDocumentFile(String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        return ALLOWED_DOCUMENT_EXTENSIONS.contains(extension);
    }
    
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            return "";
        }
        
        return fileName.substring(lastDotIndex + 1);
    }
}