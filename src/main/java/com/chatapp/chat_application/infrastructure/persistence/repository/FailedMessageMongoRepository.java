package com.chatapp.chat_application.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.chatapp.chat_application.infrastructure.persistence.document.FailedMessageDocument;

@Repository
public interface FailedMessageMongoRepository extends MongoRepository<FailedMessageDocument, String> {
    
    List<FailedMessageDocument> findByStatus(String status);
    
    Page<FailedMessageDocument> findByStatus(String status, Pageable pageable);
    
    List<FailedMessageDocument> findByQueueName(String queueName);
    
    List<FailedMessageDocument> findByFailedAtBetween(LocalDateTime start, LocalDateTime end);
    
    long countByStatus(String status);
    
    List<FailedMessageDocument> findByStatusAndRetryCountLessThan(String status, Integer maxRetries);
}