package com.chatapp.chat_application.infrastructure.persistence.repository;

import com.chatapp.chat_application.infrastructure.persistence.document.MessageDocument;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OptimizedMessageMongoRepository extends MongoRepository<MessageDocument, String> {
    
    /**
     * Find messages with pagination (Slice for better performance)
     */
    @Query("{ 'conversationId': ?0 }")
    Slice<MessageDocument> findByConversationIdOptimized(String conversationId, Pageable pageable);
    
    /**
     * Find unread messages with projection (only required fields)
     */
    @Query(value = "{ 'conversationId': ?0, 'recipientId': ?1, 'status': { $ne: 'READ' } }", 
           fields = "{ 'id': 1, 'senderId': 1, 'content': 1, 'createdAt': 1 }")
    List<MessageDocument> findUnreadMessagesProjection(String conversationId, String recipientId);
    
    /**
     * Count unread messages efficiently
     */
    @Query(value = "{ 'conversationId': ?0, 'recipientId': ?1, 'status': { $ne: 'READ' } }", 
           count = true)
    long countUnreadMessages(String conversationId, String recipientId);
    
    /**
     * Find messages by date range with compound index
     */
    @Query("{ 'conversationId': ?0, 'createdAt': { $gte: ?1, $lte: ?2 } }")
    List<MessageDocument> findByConversationIdAndDateRange(
            String conversationId, 
            LocalDateTime startDate, 
            LocalDateTime endDate,
            Pageable pageable
    );
    
    /**
     * Aggregate message statistics
     */
    @Aggregation(pipeline = {
        "{ $match: { 'conversationId': ?0 } }",
        "{ $group: { '_id': '$status', 'count': { $sum: 1 } } }"
    })
    List<MessageStatistics> getMessageStatistics(String conversationId);
    
    /**
     * Find latest message per conversation (optimized)
     */
    @Aggregation(pipeline = {
        "{ $match: { 'conversationId': { $in: ?0 } } }",
        "{ $sort: { 'conversationId': 1, 'createdAt': -1 } }",
        "{ $group: { '_id': '$conversationId', 'latestMessage': { $first: '$$ROOT' } } }",
        "{ $replaceRoot: { newRoot: '$latestMessage' } }"
    })
    List<MessageDocument> findLatestMessagesByConversations(List<String> conversationIds);
    
    /**
     * Batch update message status
     */
    @Query("{ 'conversationId': ?0, 'recipientId': ?1, 'status': { $ne: 'READ' } }")
    List<MessageDocument> findMessagesToMarkAsRead(String conversationId, String recipientId);
    
    interface MessageStatistics {
        String getStatus();
        long getCount();
    }
}