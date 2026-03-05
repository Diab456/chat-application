package com.chatapp.chat_application.infrastructure.persistence.repository;

import com.chatapp.chat_application.infrastructure.persistence.document.UserDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OptimizedUserMongoRepository extends MongoRepository<UserDocument, String> {
    
    /**
     * Find user with projection (only required fields)
     */
    @Query(value = "{ '_id': ?0 }", 
           fields = "{ 'id': 1, 'username': 1, 'email': 1, 'displayName': 1, 'avatar': 1, 'status': 1 }")
    Optional<UserDocument> findByIdProjection(String id);
    
    /**
     * Batch load users (for N+1 prevention)
     */
    @Query(value = "{ '_id': { $in: ?0 } }", 
           fields = "{ 'id': 1, 'username': 1, 'displayName': 1, 'avatar': 1, 'status': 1 }")
    List<UserDocument> findByIdsProjection(List<String> ids);
    
    /**
     * Find online users
     */
    @Query(value = "{ 'status': 'ONLINE' }", 
           fields = "{ 'id': 1, 'username': 1, 'displayName': 1, 'avatar': 1 }")
    List<UserDocument> findOnlineUsers();
    
    /**
     * Search users by username or display name
     */
    @Query(value = "{ $or: [ { 'username': { $regex: ?0, $options: 'i' } }, { 'displayName': { $regex: ?0, $options: 'i' } } ] }", 
           fields = "{ 'id': 1, 'username': 1, 'displayName': 1, 'avatar': 1 }")
    List<UserDocument> searchUsersProjection(String searchTerm);
}