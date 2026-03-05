package com.chatapp.chat_application.application.usecase.file;

import com.chatapp.chat_application.application.dto.response.file.FileUploadResponse;
import com.chatapp.chat_application.application.exception.FileUploadException;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.FileRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.domain.exception.ConversationNotFoundException;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.file.FileMetadata;
import com.chatapp.chat_application.domain.model.file.FileType;
import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.model.message.MessageStatus;
import com.chatapp.chat_application.domain.model.message.MessageType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadFileUseCase {
    
    private final FileRepositoryPort fileRepository;
    private final MessageRepositoryPort messageRepository;
    private final ConversationRepositoryPort conversationRepository;
    private final MessageQueuePort messageQueue;
    
    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024; // 50MB
    
    @Transactional
    public FileUploadResponse execute(String userId, String conversationId, byte[] fileData, 
                                     String fileName, String contentType) {
        log.info("Uploading file {} to conversation {} by user {}", fileName, conversationId, userId);
        
        validateInput(userId, conversationId, fileData, fileName);
        
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> ConversationNotFoundException.byId(conversationId));
        
        if (!conversation.hasParticipant(userId)) {
            throw new ValidationException("User is not a participant in this conversation");
        }
        
        if (fileData.length > MAX_FILE_SIZE) {
            throw new FileUploadException("File size exceeds maximum allowed size of 50MB");
        }
        
        FileType fileType = determineFileType(fileName, contentType);
        validateFileType(fileType, fileName);
        
        String fileId = generateFileId();
        String storagePath = generateStoragePath(fileId, fileName);
        String fileUrl = storeFile(fileData, storagePath);
        
        FileMetadata fileMetadata = buildFileMetadata(fileId, userId, conversationId, 
                fileName, contentType, fileData.length, fileUrl, storagePath, fileType);
        
        FileMetadata savedFile = fileRepository.save(fileMetadata);
        
        Message message = buildMessageWithFile(userId, conversationId, savedFile);
        Message savedMessage = messageRepository.save(message);
        
        conversation.updateLastMessage(savedMessage);
        conversationRepository.save(conversation);
        
        notifyFileUpload(savedFile, savedMessage, conversation);
        
        log.info("File uploaded successfully with ID: {}", fileId);
        
        return mapToResponse(savedFile);
    }
    
    private void validateInput(String userId, String conversationId, byte[] fileData, String fileName) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID is required");
        }
        
        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
        
        if (fileData == null || fileData.length == 0) {
            throw new FileUploadException("File data is required");
        }
        
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new FileUploadException("File name is required");
        }
    }
    
    private FileType determineFileType(String fileName, String contentType) {
        if (contentType != null && !contentType.isEmpty()) {
            return FileType.fromMimeType(contentType);
        }
        
        if (fileName == null) {
            return FileType.OTHER;
        }
        
        return FileType.fromFileName(fileName);
    }
    
    private void validateFileType(FileType fileType, String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        
        if (!fileType.isExtensionAllowed(extension)) {
            throw new FileUploadException("Invalid file extension: " + extension);
        }
    }
    
    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex + 1) : "";
    }
    
    private String generateFileId() {
        return UUID.randomUUID().toString();
    }
    
    private String generateStoragePath(String fileId, String fileName) {
        String extension = getFileExtension(fileName);
        return "uploads/" + LocalDateTime.now().getYear() + "/" + 
               LocalDateTime.now().getMonthValue() + "/" + fileId + "." + extension;
    }
    
    private String storeFile(byte[] fileData, String storagePath) {
        log.debug("Storing file to path: {} (size: {} bytes)", storagePath, fileData.length);
        return "https://storage.example.com/" + storagePath;
    }
    
    private FileMetadata buildFileMetadata(String fileId, String userId, String conversationId,
                                          String fileName, String contentType, long fileSize,
                                          String fileUrl, String storagePath, FileType fileType) {
        return FileMetadata.builder()
                .id(fileId)
                .uploadedBy(userId)
                .conversationId(conversationId)
                .fileName(fileName)
                .originalFileName(fileName)
                .mimeType(contentType)
                .fileSize(fileSize)
                .fileType(fileType)
                .fileUrl(fileUrl)
                .storagePath(storagePath)
                .uploadedAt(LocalDateTime.now())
                .build();
    }
    
    private Message buildMessageWithFile(String userId, String conversationId, FileMetadata file) {
        var metadata = new HashMap<String, Object>();
        metadata.put("fileId", file.getId());
        metadata.put("fileName", file.getFileName());
        metadata.put("fileSize", file.getFileSize());
        metadata.put("fileUrl", file.getFileUrl());
        metadata.put("mimeType", file.getMimeType());
        
        MessageType messageType = switch (file.getFileType()) {
            case IMAGE -> MessageType.IMAGE;
            case VIDEO -> MessageType.VIDEO;
            case AUDIO -> MessageType.AUDIO;
            default -> MessageType.FILE;
        };
        
        return Message.builder()
                .conversationId(conversationId)
                .senderId(userId)
                .content(file.getFileName())
                .type(messageType)
                .status(MessageStatus.SENT)
                .metadata(metadata)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .edited(false)
                .build();
    }
    
    private void notifyFileUpload(FileMetadata file, Message message, Conversation conversation) {
        var notification = new HashMap<String, Object>();
        notification.put("action", "file_uploaded");
        notification.put("fileId", file.getId());
        notification.put("fileName", file.getFileName());
        notification.put("messageId", message.getId());
        notification.put("conversationId", conversation.getId());
        notification.put("uploadedBy", file.getUploadedBy());
        notification.put("timestamp", LocalDateTime.now());
        
        for (String participantId : conversation.getParticipants()) {
            if (!participantId.equals(file.getUploadedBy())) {
                messageQueue.sendToUser(participantId, notification);
            }
        }
    }
    
    private FileUploadResponse mapToResponse(FileMetadata file) {
        return FileUploadResponse.builder()
                .fileId(file.getId())
                .fileName(file.getFileName())
                .fileSize(file.getFileSize())
                .fileType(file.getFileType().name())
                .fileUrl(file.getFileUrl())
                .contentType(file.getMimeType())
                .uploadedAt(file.getUploadedAt())
                .build();
    }
}