package com.chatapp.chat_application.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.chatapp.chat_application.infrastructure.persistence.document.ConversationDocument;

@Repository
public interface ConversationMongoRepository extends MongoRepository<ConversationDocument, String> {
    
    List<ConversationDocument> findByParticipantsContaining(String userId, Pageable pageable);
    
    long countByParticipantsContaining(String userId);
    
    List<ConversationDocument> findByParticipantsContainingAndArchived(String userId, boolean archived, Pageable pageable);
    
    long countByParticipantsContainingAndArchived(String userId, boolean archived);
    
    @Query("{ 'participants': { $all: ?0 }, 'type': ?1 }")
    Optional<ConversationDocument> findByParticipantsContainingAllAndType(List<String> participants, String type);
}