package com.chatapp.chat_application.domain.model.file;

import java.util.Arrays;
import java.util.List;

/**
 * FileType Enum
 * Represents different types of files that can be uploaded
 */
public enum FileType {
    
    /**
     * Image files (jpg, png, gif, etc.)
     */
    IMAGE("Image", "Image file", 
          Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp", "svg"),
          Arrays.asList("image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp", "image/svg+xml"),
          10 * 1024 * 1024), // 10 MB
    
    /**
     * Video files (mp4, avi, mov, etc.)
     */
    VIDEO("Video", "Video file",
          Arrays.asList("mp4", "avi", "mov", "wmv", "flv", "mkv", "webm"),
          Arrays.asList("video/mp4", "video/x-msvideo", "video/quicktime", "video/x-ms-wmv", "video/webm"),
          100 * 1024 * 1024), // 100 MB
    
    /**
     * Audio files (mp3, wav, etc.)
     */
    AUDIO("Audio", "Audio file",
          Arrays.asList("mp3", "wav", "ogg", "m4a", "flac", "aac"),
          Arrays.asList("audio/mpeg", "audio/wav", "audio/ogg", "audio/mp4", "audio/flac", "audio/aac"),
          20 * 1024 * 1024), // 20 MB
    
    /**
     * Document files (pdf, doc, txt, etc.)
     */
    DOCUMENT("Document", "Document file",
             Arrays.asList("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf", "odt"),
             Arrays.asList("application/pdf", "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                          "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                          "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                          "text/plain", "application/rtf"),
             20 * 1024 * 1024), // 20 MB
    
    /**
     * Archive files (zip, rar, etc.)
     */
    ARCHIVE("Archive", "Archive file",
            Arrays.asList("zip", "rar", "7z", "tar", "gz"),
            Arrays.asList("application/zip", "application/x-rar-compressed", "application/x-7z-compressed",
                         "application/x-tar", "application/gzip"),
            50 * 1024 * 1024), // 50 MB
    
    /**
     * Other/Unknown file types
     */
    OTHER("Other", "Other file type",
          Arrays.asList(),
          Arrays.asList(),
          10 * 1024 * 1024); // 10 MB
    
    private final String displayName;
    private final String description;
    private final List<String> allowedExtensions;
    private final List<String> allowedMimeTypes;
    private final long maxFileSize;
    
    FileType(String displayName, String description, List<String> allowedExtensions, 
             List<String> allowedMimeTypes, long maxFileSize) {
        this.displayName = displayName;
        this.description = description;
        this.allowedExtensions = allowedExtensions;
        this.allowedMimeTypes = allowedMimeTypes;
        this.maxFileSize = maxFileSize;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public List<String> getAllowedExtensions() {
        return allowedExtensions;
    }
    
    public List<String> getAllowedMimeTypes() {
        return allowedMimeTypes;
    }
    
    public long getMaxFileSize() {
        return maxFileSize;
    }
    
    /**
     * Checks if the file type is media (image, video, audio)
     */
    public boolean isMedia() {
        return this == IMAGE || this == VIDEO || this == AUDIO;
    }
    
    /**
     * Checks if the file type supports thumbnails
     */
    public boolean supportsThumbnail() {
        return this == IMAGE || this == VIDEO;
    }
    
    /**
     * Checks if the file type has duration
     */
    public boolean hasDuration() {
        return this == VIDEO || this == AUDIO;
    }
    
    /**
     * Checks if the file type has dimensions
     */
    public boolean hasDimensions() {
        return this == IMAGE || this == VIDEO;
    }
    
    /**
     * Gets FileType from file extension
     */
    public static FileType fromExtension(String extension) {
        if (extension == null || extension.trim().isEmpty()) {
            return OTHER;
        }
        
        String ext = extension.toLowerCase().trim();
        if (ext.startsWith(".")) {
            ext = ext.substring(1);
        }
        
        for (FileType type : FileType.values()) {
            if (type.allowedExtensions.contains(ext)) {
                return type;
            }
        }
        
        return OTHER;
    }
    
    /**
     * Gets FileType from MIME type
     */
    public static FileType fromMimeType(String mimeType) {
        if (mimeType == null || mimeType.trim().isEmpty()) {
            return OTHER;
        }
        
        String mime = mimeType.toLowerCase().trim();
        
        for (FileType type : FileType.values()) {
            if (type.allowedMimeTypes.stream().anyMatch(mime::startsWith)) {
                return type;
            }
        }
        
        return OTHER;
    }
    
    /**
     * Gets FileType from filename
     */
    public static FileType fromFileName(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return OTHER;
        }
        
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1);
        return fromExtension(extension);
    }
    
    /**
     * Validates if extension is allowed for this file type
     */
    public boolean isExtensionAllowed(String extension) {
        if (extension == null) {
            return false;
        }
        String ext = extension.toLowerCase().trim();
        if (ext.startsWith(".")) {
            ext = ext.substring(1);
        }
        return this.allowedExtensions.contains(ext);
    }
    
    /**
     * Validates if MIME type is allowed for this file type
     */
    public boolean isMimeTypeAllowed(String mimeType) {
        if (mimeType == null) {
            return false;
        }
        String mime = mimeType.toLowerCase().trim();
        return this.allowedMimeTypes.stream().anyMatch(mime::startsWith);
    }
    
    /**
     * Validates if file size is within limit
     */
    public boolean isFileSizeAllowed(long fileSize) {
        return fileSize > 0 && fileSize <= this.maxFileSize;
    }
}