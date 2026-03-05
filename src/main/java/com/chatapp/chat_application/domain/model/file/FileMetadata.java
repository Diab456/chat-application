package com.chatapp.chat_application.domain.model.file;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * FileMetadata Domain Model
 * Represents metadata for files shared in conversations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMetadata {
    
    private String id;
    private String messageId;
    private String conversationId;
    private String uploadedBy;
    private String fileName;
    private String originalFileName;
    private long fileSize;
    private FileType fileType;
    private String mimeType;
    private String fileUrl;
    private String thumbnailUrl;
    private String storagePath;
    private String checksum;
    private Integer width;
    private Integer height;
    private Integer duration;
    private LocalDateTime uploadedAt;
    private LocalDateTime expiresAt;
    private boolean deleted;
    private LocalDateTime deletedAt;
    
    // Business Logic Methods
    
    /**
     * Marks the file as deleted (soft delete)
     */
    public void markAsDeleted() {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
    }
    
    /**
     * Restores a deleted file
     */
    public void restore() {
        this.deleted = false;
        this.deletedAt = null;
    }
    
    /**
     * Checks if file is deleted
     */
    public boolean isDeleted() {
        return this.deleted;
    }
    
    /**
     * Checks if file has expired
     */
    public boolean isExpired() {
        if (this.expiresAt == null) {
            return false;
        }
        return LocalDateTime.now().isAfter(this.expiresAt);
    }
    
    /**
     * Checks if file is an image
     */
    public boolean isImage() {
        return this.fileType == FileType.IMAGE;
    }
    
    /**
     * Checks if file is a video
     */
    public boolean isVideo() {
        return this.fileType == FileType.VIDEO;
    }
    
    /**
     * Checks if file is an audio
     */
    public boolean isAudio() {
        return this.fileType == FileType.AUDIO;
    }
    
    /**
     * Checks if file is a document
     */
    public boolean isDocument() {
        return this.fileType == FileType.DOCUMENT;
    }
    
    /**
     * Gets file size in human-readable format
     */
    public String getFormattedFileSize() {
        if (fileSize < 1024) {
            return fileSize + " B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.2f KB", fileSize / 1024.0);
        } else if (fileSize < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", fileSize / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", fileSize / (1024.0 * 1024.0 * 1024.0));
        }
    }
    
    /**
     * Gets file extension from file name
     */
    public String getFileExtension() {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }
    
    /**
     * Checks if file has a thumbnail
     */
    public boolean hasThumbnail() {
        return this.thumbnailUrl != null && !this.thumbnailUrl.trim().isEmpty();
    }
    
    /**
     * Checks if file has dimensions (for images/videos)
     */
    public boolean hasDimensions() {
        return this.width != null && this.height != null && this.width > 0 && this.height > 0;
    }
    
    /**
     * Checks if file has duration (for audio/video)
     */
    public boolean hasDuration() {
        return this.duration != null && this.duration > 0;
    }
    
    /**
     * Gets duration in human-readable format (MM:SS)
     */
    public String getFormattedDuration() {
        if (duration == null || duration <= 0) {
            return "00:00";
        }
        int minutes = duration / 60;
        int seconds = duration % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
    
    /**
     * Sets expiration time from now
     */
    public void setExpirationInDays(int days) {
        if (days > 0) {
            this.expiresAt = LocalDateTime.now().plusDays(days);
        }
    }
    
    /**
     * Checks if file size is within limit
     */
    public boolean isWithinSizeLimit(long maxSizeBytes) {
        return this.fileSize <= maxSizeBytes;
    }
    
    /**
     * Validates file metadata
     */
    public boolean isValid() {
        return messageId != null && !messageId.trim().isEmpty()
                && fileName != null && !fileName.trim().isEmpty()
                && fileSize > 0
                && fileType != null
                && uploadedBy != null && !uploadedBy.trim().isEmpty();
    }
    
    /**
     * Checks if the file belongs to a specific user
     */
    public boolean belongsToUser(String userId) {
        return Objects.equals(this.uploadedBy, userId);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FileMetadata that = (FileMetadata) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}