package com.chatapp.chat_application.infrastructure.persistence.repository;

import com.chatapp.chat_application.infrastructure.persistence.document.MessageDocument;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageMongoRepository extends MongoRepository<MessageDocument, String> {
    
    List<MessageDocument> findByConversationIdOrderByCreatedAtDesc(String conversationId, Pageable pageable);
    
    long countByConversationId(String conversationId);
    
    List<MessageDocument> findByConversationIdAndRecipientIdAndStatusNot(String conversationId, String recipientId, String status);
    
    long deleteByConversationId(String conversationId);
}