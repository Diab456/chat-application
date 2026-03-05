package com.chatapp.chat_application.infrastructure.persistence.repository;

import com.chatapp.chat_application.infrastructure.persistence.document.UserDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserMongoRepository extends MongoRepository<UserDocument, String> {
    
    Optional<UserDocument> findByEmail(String email);
    
    Optional<UserDocument> findByUsername(String username);
    
    boolean existsByEmail(String email);
    
    boolean existsByUsername(String username);
    
    List<UserDocument> findByIdIn(List<String> ids);
}