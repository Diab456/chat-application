package com.chatapp.chat_application.infrastructure.persistence.document;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "file_metadata")
public class FileMetadataDocument {
    
    @Id
    private String id;
    
    @Indexed
    private String messageId;
    
    @Indexed
    private String conversationId;
    
    @Indexed
    private String uploadedBy;
    
    private String fileName;
    private String originalFileName;
    private long fileSize;
    private String fileType;
    private String mimeType;
    private String fileUrl;
    private String thumbnailUrl;
    private String storagePath;
    private String checksum;
    private Integer width;
    private Integer height;
    private Integer duration;
    
    @Indexed
    private LocalDateTime uploadedAt;
    
    private LocalDateTime expiresAt;
    private boolean deleted;
    private LocalDateTime deletedAt;
}