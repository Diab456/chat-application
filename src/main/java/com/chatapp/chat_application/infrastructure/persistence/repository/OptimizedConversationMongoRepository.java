package com.chatapp.chat_application.infrastructure.persistence.repository;

import com.chatapp.chat_application.infrastructure.persistence.document.ConversationDocument;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OptimizedConversationMongoRepository extends MongoRepository<ConversationDocument, String> {
    
    /**
     * Find conversations with pagination (Slice instead of Page for better performance)
     */
    @Query("{ 'participants': ?0 }")
    Slice<ConversationDocument> findByParticipantsContainingOptimized(String userId, Pageable pageable);
    
    /**
     * Find active conversations with projection
     */
    @Query(value = "{ 'participants': ?0, 'archived': false }", 
           fields = "{ 'id': 1, 'type': 1, 'participants': 1, 'groupName': 1, 'lastMessage': 1, 'updatedAt': 1 }")
    Slice<ConversationDocument> findActiveConversationsProjection(String userId, Pageable pageable);
    
    /**
     * Find conversation by participants (optimized with compound index)
     */
    @Query("{ 'participants': { $all: [?0, ?1] }, 'type': 'PRIVATE' }")
    Optional<ConversationDocument> findPrivateConversationBetweenUsers(String userId1, String userId2);
    
    /**
     * Aggregate unread message counts
     */
    @Aggregation(pipeline = {
        "{ $match: { 'participants': ?0 } }",
        "{ $lookup: { from: 'messages', localField: 'id', foreignField: 'conversationId', as: 'messages' } }",
        "{ $project: { 'id': 1, 'unreadCount': { $size: { $filter: { input: '$messages', as: 'msg', cond: { $and: [ { $eq: ['$$msg.recipientId', ?0] }, { $ne: ['$$msg.status', 'READ'] } ] } } } } } }"
    })
    List<ConversationUnreadCount> getUnreadCounts(String userId);
    
    /**
     * Find conversations with unread messages
     */
    @Query("{ 'participants': ?0, 'unreadCount.?0': { $gt: 0 } }")
    List<ConversationDocument> findConversationsWithUnreadMessages(String userId);
    
    /**
     * Batch load conversations by IDs (for N+1 prevention)
     */
    @Query("{ '_id': { $in: ?0 } }")
    List<ConversationDocument> findByIdsIn(List<String> ids);
    
    interface ConversationUnreadCount {
        String getId();
        int getUnreadCount();
    }
}