package com.chatapp.chat_application.application.port.in;

import com.chatapp.chat_application.application.dto.response.file.FileUploadResponse;
import com.chatapp.chat_application.domain.model.file.FileMetadata;

public interface FileServicePort {
    
    FileUploadResponse uploadFile(String userId, String conversationId, byte[] fileData, 
                                  String fileName, String contentType);
    
    String getDownloadUrl(String fileId, String userId);
    
    byte[] downloadFile(String fileId, String userId);
    
    FileMetadata getFileMetadata(String fileId, String userId);
    
    void deleteFile(String fileId, String userId);
    
    void permanentlyDeleteFile(String fileId, String userId);
}