package com.chatapp.chat_application.infrastructure.persistence.repository;

import com.chatapp.chat_application.infrastructure.persistence.document.GroupChatDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GroupChatMongoRepository extends MongoRepository<GroupChatDocument, String> {
    
    Optional<GroupChatDocument> findByConversationId(String conversationId);
}