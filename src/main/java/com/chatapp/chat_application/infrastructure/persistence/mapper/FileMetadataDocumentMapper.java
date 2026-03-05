package com.chatapp.chat_application.infrastructure.persistence.mapper;

import com.chatapp.chat_application.domain.model.file.FileMetadata;
import com.chatapp.chat_application.domain.model.file.FileType;
import com.chatapp.chat_application.infrastructure.persistence.document.FileMetadataDocument;
import org.springframework.stereotype.Component;

@Component
public class FileMetadataDocumentMapper {
    
    public FileMetadataDocument toDocument(FileMetadata fileMetadata) {
        if (fileMetadata == null) {
            return null;
        }
        
        return FileMetadataDocument.builder()
                .id(fileMetadata.getId())
                .messageId(fileMetadata.getMessageId())
                .conversationId(fileMetadata.getConversationId())
                .uploadedBy(fileMetadata.getUploadedBy())
                .fileName(fileMetadata.getFileName())
                .originalFileName(fileMetadata.getOriginalFileName())
                .fileSize(fileMetadata.getFileSize())
                .fileType(fileMetadata.getFileType() != null ? fileMetadata.getFileType().name() : null)
                .mimeType(fileMetadata.getMimeType())
                .fileUrl(fileMetadata.getFileUrl())
                .thumbnailUrl(fileMetadata.getThumbnailUrl())
                .storagePath(fileMetadata.getStoragePath())
                .checksum(fileMetadata.getChecksum())
                .width(fileMetadata.getWidth())
                .height(fileMetadata.getHeight())
                .duration(fileMetadata.getDuration())
                .uploadedAt(fileMetadata.getUploadedAt())
                .expiresAt(fileMetadata.getExpiresAt())
                .deleted(fileMetadata.isDeleted())
                .deletedAt(fileMetadata.getDeletedAt())
                .build();
    }
    
    public FileMetadata toDomain(FileMetadataDocument document) {
        if (document == null) {
            return null;
        }
        
        FileType fileType = FileType.OTHER;
        if (document.getFileType() != null) {
            try {
                fileType = FileType.valueOf(document.getFileType());
            } catch (IllegalArgumentException e) {
                fileType = FileType.OTHER;
            }
        }
        
        return FileMetadata.builder()
                .id(document.getId())
                .messageId(document.getMessageId())
                .conversationId(document.getConversationId())
                .uploadedBy(document.getUploadedBy())
                .fileName(document.getFileName())
                .originalFileName(document.getOriginalFileName())
                .fileSize(document.getFileSize())
                .fileType(fileType)
                .mimeType(document.getMimeType())
                .fileUrl(document.getFileUrl())
                .thumbnailUrl(document.getThumbnailUrl())
                .storagePath(document.getStoragePath())
                .checksum(document.getChecksum())
                .width(document.getWidth())
                .height(document.getHeight())
                .duration(document.getDuration())
                .uploadedAt(document.getUploadedAt())
                .expiresAt(document.getExpiresAt())
                .deleted(document.isDeleted())
                .deletedAt(document.getDeletedAt())
                .build();
    }
}