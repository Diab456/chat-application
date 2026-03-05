package com.chatapp.chat_application.application.usecase.file;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chatapp.chat_application.application.exception.FileUploadException;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.FileRepositoryPort;
import com.chatapp.chat_application.domain.exception.ConversationNotFoundException;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.file.FileMetadata;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DownloadFileUseCase {
    
    private final FileRepositoryPort fileRepository;
    private final ConversationRepositoryPort conversationRepository;
    
    @Transactional(readOnly = true)
    public String execute(String fileId, String userId) {
        log.info("Downloading file {} by user {}", fileId, userId);
        
        validateInput(fileId, userId);
        
        FileMetadata file = fileRepository.findById(fileId)
                .orElseThrow(() -> new FileUploadException("File not found"));
        
        if (file.isDeleted()) {
            throw new FileUploadException("File has been deleted");
        }
        
        if (file.isExpired()) {
            throw new FileUploadException("File has expired");
        }
        
        Conversation conversation = conversationRepository.findById(file.getConversationId())
                .orElseThrow(() -> ConversationNotFoundException.byId(file.getConversationId()));
        
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User does not have access to this file");
        }
        
        log.info("File {} downloaded successfully", fileId);
        
        return generateDownloadUrl(file);
    }
    
    @Transactional(readOnly = true)
    public byte[] executeGetContent(String fileId, String userId) {
        log.info("Getting file content {} by user {}", fileId, userId);
        
        validateInput(fileId, userId);
        
        FileMetadata file = fileRepository.findById(fileId)
                .orElseThrow(() -> new FileUploadException("File not found"));
        
        if (file.isDeleted()) {
            throw new FileUploadException("File has been deleted");
        }
        
        Conversation conversation = conversationRepository.findById(file.getConversationId())
                .orElseThrow(() -> ConversationNotFoundException.byId(file.getConversationId()));
        
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User does not have access to this file");
        }
        
        return retrieveFileContent(file.getStoragePath());
    }
    
    @Transactional(readOnly = true)
    public FileMetadata executeGetMetadata(String fileId, String userId) {
        log.info("Getting file metadata {} by user {}", fileId, userId);
        
        validateInput(fileId, userId);
        
        FileMetadata file = fileRepository.findById(fileId)
                .orElseThrow(() -> new FileUploadException("File not found"));
        
        Conversation conversation = conversationRepository.findById(file.getConversationId())
                .orElseThrow(() -> ConversationNotFoundException.byId(file.getConversationId()));
        
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User does not have access to this file");
        }
        
        return file;
    }
    
    private void validateInput(String fileId, String userId) {
        if (fileId == null || fileId.trim().isEmpty()) {
            throw new ValidationException("File ID is required");
        }
        
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
    }
    
    private String generateDownloadUrl(FileMetadata file) {
        return file.getFileUrl() + "?token=" + generateTemporaryToken(file.getId());
    }
    
    private String generateTemporaryToken(String fileId) {
        return "temp_token_" + fileId + "_" + System.currentTimeMillis();
    }
    
    private byte[] retrieveFileContent(String storagePath) {
        log.debug("Retrieving file content from storage path: {}", storagePath);
        return new byte[0];
    }
}