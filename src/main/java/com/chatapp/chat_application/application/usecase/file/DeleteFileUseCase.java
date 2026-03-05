package com.chatapp.chat_application.application.usecase.file;

import com.chatapp.chat_application.application.exception.FileUploadException;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.FileRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatapp.chat_application.domain.model.file.FileMetadata;
import java.time.LocalDateTime;
import java.util.HashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteFileUseCase {
    
    private final FileRepositoryPort fileRepository;
    private final MessageQueuePort messageQueue;
    
    @Transactional
    public void execute(String fileId, String userId) {
        log.info("Deleting file {} by user {}", fileId, userId);
        
        validateInput(fileId, userId);
        
        FileMetadata file = fileRepository.findById(fileId)
                .orElseThrow(() -> new FileUploadException("File not found"));
        
        if (!file.getUploadedBy().equals(userId)) {
            throw new ValidationException("Only the file uploader can delete this file");
        }
        
        if (file.isDeleted()) {
            throw new FileUploadException("File already deleted");
        }
        
        file.markAsDeleted();
        fileRepository.save(file);
        
        notifyFileDeletion(file);
        
        log.info("File {} marked as deleted successfully", fileId);
    }
    
    @Transactional
    public void executeHardDelete(String fileId, String userId) {
        log.info("Hard deleting file {} by user {}", fileId, userId);
        
        validateInput(fileId, userId);
        
        FileMetadata file = fileRepository.findById(fileId)
                .orElseThrow(() -> new FileUploadException("File not found"));
        
        if (!file.getUploadedBy().equals(userId)) {
            throw new ValidationException("Only the file uploader can delete this file");
        }
        
        deleteFromStorage(file);
        
        fileRepository.delete(fileId);
        
        notifyFileDeletion(file);
        
        log.info("File {} permanently deleted", fileId);
    }
    
    @Transactional
    public void executeBatchDelete(String conversationId, String userId) {
        log.info("Batch deleting files in conversation {} by user {}", conversationId, userId);
        
        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
        
        var files = fileRepository.findByConversationId(conversationId);
        
        int deletedCount = 0;
        for (FileMetadata file : files) {
            if (file.getUploadedBy().equals(userId) && !file.isDeleted()) {
                file.markAsDeleted();
                fileRepository.save(file);
                deletedCount++;
            }
        }
        
        log.info("Batch deleted {} files from conversation {}", deletedCount, conversationId);
    }
    
    private void validateInput(String fileId, String userId) {
        if (fileId == null || fileId.trim().isEmpty()) {
            throw new ValidationException("File ID is required");
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
    }
    
    private void deleteFromStorage(FileMetadata file) {
        // Placeholder - will delete from actual storage (S3/local)
        log.debug("Deleting file from storage: {}", file.getStoragePath());
    }
    
    private void notifyFileDeletion(FileMetadata file) {
        var notification = new HashMap<String, Object>();
        notification.put("action", "file_deleted");
        notification.put("fileId", file.getId());
        notification.put("fileName", file.getFileName());
        notification.put("conversationId", file.getConversationId());
        notification.put("deletedBy", file.getUploadedBy());
        notification.put("timestamp", LocalDateTime.now());
        
        messageQueue.notifyFileDeleted(file.getConversationId(), notification);
    }
}