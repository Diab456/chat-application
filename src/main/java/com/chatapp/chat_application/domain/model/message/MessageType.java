package com.chatapp.chat_application.domain.model.message;

/**
 * MessageType Enum
 * Represents different types of messages that can be sent
 */
public enum MessageType {
    
    /**
     * Plain text message
     */
    TEXT("Text", "Plain text message", "text/plain"),
    
    /**
     * Image message
     */
    IMAGE("Image", "Image message", "image/*"),
    
    /**
     * File attachment message
     */
    FILE("File", "File attachment", "application/octet-stream"),
    
    /**
     * Video message
     */
    VIDEO("Video", "Video message", "video/*"),
    
    /**
     * Audio message
     */
    AUDIO("Audio", "Audio message", "audio/*"),
    
    /**
     * Location message
     */
    LOCATION("Location", "Location coordinates", "application/json"),
    
    /**
     * System message (e.g., user joined, left group)
     */
    SYSTEM("System", "System notification", "text/plain");
    
    private final String displayName;
    private final String description;
    private final String mimeType;
    
    MessageType(String displayName, String description, String mimeType) {
        this.displayName = displayName;
        this.description = description;
        this.mimeType = mimeType;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getMimeType() {
        return mimeType;
    }
    
    /**
     * Checks if the message type is text
     */
    public boolean isText() {
        return this == TEXT;
    }
    
    /**
     * Checks if the message type is media (image, video, audio)
     */
    public boolean isMedia() {
        return this == IMAGE || this == VIDEO || this == AUDIO;
    }
    
    /**
     * Checks if the message type is a file
     */
    public boolean isFile() {
        return this == FILE;
    }
    
    /**
     * Checks if the message type requires file storage
     */
    public boolean requiresFileStorage() {
        return this == IMAGE || this == VIDEO || this == AUDIO || this == FILE;
    }
    
    /**
     * Checks if the message type is a system message
     */
    public boolean isSystem() {
        return this == SYSTEM;
    }
    
    /**
     * Checks if the message type can be edited
     */
    public boolean isEditable() {
        return this == TEXT;
    }
    
    /**
     * Gets MessageType from string value
     */
    public static MessageType fromString(String type) {
        if (type == null) {
            return TEXT;
        }
        try {
            return MessageType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            return TEXT;
        }
    }
    
    /**
     * Gets MessageType from MIME type
     */
    public static MessageType fromMimeType(String mimeType) {
        if (mimeType == null) {
            return FILE;
        }
        
        if (mimeType.startsWith("text/")) {
            return TEXT;
        } else if (mimeType.startsWith("image/")) {
            return IMAGE;
        } else if (mimeType.startsWith("video/")) {
            return VIDEO;
        } else if (mimeType.startsWith("audio/")) {
            return AUDIO;
        } else {
            return FILE;
        }
    }
}