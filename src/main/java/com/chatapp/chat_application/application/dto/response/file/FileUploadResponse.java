package com.chatapp.chat_application.application.dto.response.file;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponse {
    
    private String fileId;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private String fileUrl;
    private String contentType;
    private LocalDateTime uploadedAt;
}