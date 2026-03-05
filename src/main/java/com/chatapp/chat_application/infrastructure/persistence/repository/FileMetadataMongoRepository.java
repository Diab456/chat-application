package com.chatapp.chat_application.infrastructure.persistence.repository;

import com.chatapp.chat_application.infrastructure.persistence.document.FileMetadataDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileMetadataMongoRepository extends MongoRepository<FileMetadataDocument, String> {
    
    List<FileMetadataDocument> findByConversationId(String conversationId);
    
    List<FileMetadataDocument> findByUploadedBy(String userId);
}