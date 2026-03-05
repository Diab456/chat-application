package com.chatapp.chat_application.shared.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomMetrics {
    
    private final MeterRegistry meterRegistry;
    
    // Atomic counters for gauges
    private final AtomicInteger onlineUsersCount = new AtomicInteger(0);
    private final AtomicInteger activeWebSocketConnections = new AtomicInteger(0);
    private final AtomicInteger queuedMessages = new AtomicInteger(0);
    
    // ==================== MESSAGE METRICS ====================
    
    /**
     * Record message sent
     */
    public void recordMessageSent(String messageType) {
        Counter.builder("chat.message.sent")
                .tag("type", messageType != null ? messageType : "UNKNOWN")
                .description("Number of messages sent")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record message delivered
     */
    public void recordMessageDelivered() {
        Counter.builder("chat.message.delivered")
                .description("Number of messages delivered")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record message read
     */
    public void recordMessageRead() {
        Counter.builder("chat.message.read")
                .description("Number of messages read")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record message failed
     */
    public void recordMessageFailed(String reason) {
        Counter.builder("chat.message.failed")
                .tag("reason", reason != null ? reason : "UNKNOWN")
                .description("Number of failed messages")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record message send time
     */
    public void recordMessageSendTime(long milliseconds) {
        Timer.builder("chat.message.send.time")
                .description("Time to send message")
                .register(meterRegistry)
                .record(milliseconds, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Record message processing time
     */
    public void recordMessageProcessingTime(long milliseconds) {
        Timer.builder("chat.message.process.time")
                .description("Time to process message")
                .register(meterRegistry)
                .record(milliseconds, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Record message size
     */
    public void recordMessageSize(long bytes) {
        DistributionSummary.builder("chat.message.size")
                .description("Message size in bytes")
                .baseUnit("bytes")
                .register(meterRegistry)
                .record(bytes);
    }
    
    /**
     * Record batch message operation
     */
    public void recordBatchMessageOperation(int messageCount, long milliseconds) {
        Counter.builder("chat.message.batch")
                .description("Batch message operations")
                .register(meterRegistry)
                .increment(messageCount);
        
        Timer.builder("chat.message.batch.time")
                .description("Time for batch message operation")
                .register(meterRegistry)
                .record(milliseconds, TimeUnit.MILLISECONDS);
    }
    
    // ==================== USER METRICS ====================
    
    /**
     * Record user login
     */
    public void recordUserLogin(String method) {
        Counter.builder("chat.user.login")
                .tag("method", method != null ? method : "PASSWORD")
                .description("Number of user logins")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record user logout
     */
    public void recordUserLogout() {
        Counter.builder("chat.user.logout")
                .description("Number of user logouts")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record user registration
     */
    public void recordUserRegistration() {
        Counter.builder("chat.user.registration")
                .description("Number of user registrations")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record failed login attempt
     */
    public void recordFailedLoginAttempt(String reason) {
        Counter.builder("chat.user.login.failed")
                .tag("reason", reason != null ? reason : "INVALID_CREDENTIALS")
                .description("Number of failed login attempts")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Update online users count
     */
    public void updateOnlineUsersCount(int count) {
        onlineUsersCount.set(count);
        
        Gauge.builder("chat.user.online", onlineUsersCount, AtomicInteger::get)
                .description("Number of online users")
                .register(meterRegistry);
    }
    
    /**
     * Record user session duration
     */
    public void recordUserSessionDuration(long seconds) {
        DistributionSummary.builder("chat.user.session.duration")
                .description("User session duration in seconds")
                .baseUnit("seconds")
                .register(meterRegistry)
                .record(seconds);
    }
    
    // ==================== CONVERSATION METRICS ====================
    
    /**
     * Record conversation created
     */
    public void recordConversationCreated(String type) {
        Counter.builder("chat.conversation.created")
                .tag("type", type != null ? type : "UNKNOWN")
                .description("Number of conversations created")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record conversation deleted
     */
    public void recordConversationDeleted(String type) {
        Counter.builder("chat.conversation.deleted")
                .tag("type", type)
                .description("Number of conversations deleted")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record conversation archived
     */
    public void recordConversationArchived() {
        Counter.builder("chat.conversation.archived")
                .description("Number of conversations archived")
                .register(meterRegistry)
                .increment();
    }
    
    // ==================== GROUP METRICS ====================
    
    /**
     * Record group created
     */
    public void recordGroupCreated(int memberCount) {
        Counter.builder("chat.group.created")
                .description("Number of groups created")
                .register(meterRegistry)
                .increment();
        
        DistributionSummary.builder("chat.group.size")
                .description("Group size at creation")
                .register(meterRegistry)
                .record(memberCount);
    }
    
    /**
     * Record member added to group
     */
    public void recordMemberAdded() {
        Counter.builder("chat.group.member.added")
                .description("Number of members added to groups")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record member removed from group
     */
    public void recordMemberRemoved() {
        Counter.builder("chat.group.member.removed")
                .description("Number of members removed from groups")
                .register(meterRegistry)
                .increment();
    }
    
    // ==================== FILE METRICS ====================
    
    /**
     * Record file uploaded
     */
    public void recordFileUploaded(String fileType, long sizeBytes) {
        Counter.builder("chat.file.uploaded")
                .tag("type", fileType != null ? fileType : "UNKNOWN")
                .description("Number of files uploaded")
                .register(meterRegistry)
                .increment();
        
        DistributionSummary.builder("chat.file.size")
                .tag("type", fileType != null ? fileType : "UNKNOWN")
                .description("File size in bytes")
                .baseUnit("bytes")
                .register(meterRegistry)
                .record(sizeBytes);
    }
    
    /**
     * Record file downloaded
     */
    public void recordFileDownloaded(String fileType) {
        Counter.builder("chat.file.downloaded")
                .tag("type", fileType)
                .description("Number of files downloaded")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record file deleted
     */
    public void recordFileDeleted(String fileType) {
        Counter.builder("chat.file.deleted")
                .tag("type", fileType)
                .description("Number of files deleted")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record file upload time
     */
    public void recordFileUploadTime(long milliseconds, long sizeBytes) {
        Timer.builder("chat.file.upload.time")
                .description("Time to upload file")
                .register(meterRegistry)
                .record(milliseconds, TimeUnit.MILLISECONDS);
        
        // Calculate upload speed (bytes per second)
        if (milliseconds > 0) {
            double speedBytesPerSecond = (sizeBytes * 1000.0) / milliseconds;
            DistributionSummary.builder("chat.file.upload.speed")
                    .description("File upload speed in bytes per second")
                    .baseUnit("bytes/s")
                    .register(meterRegistry)
                    .record(speedBytesPerSecond);
        }
    }
    
    // ==================== ERROR METRICS ====================
    
    /**
     * Record error
     */
    public void recordError(String errorType) {
        Counter.builder("chat.error")
                .tag("type", errorType != null ? errorType : "UNKNOWN")
                .description("Number of errors")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record error with severity
     */
    public void recordError(String errorType, String severity) {
        Counter.builder("chat.error")
                .tag("type", errorType != null ? errorType : "UNKNOWN")
                .tag("severity", severity != null ? severity : "ERROR")
                .description("Number of errors by severity")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record validation error
     */
    public void recordValidationError(String field) {
        Counter.builder("chat.validation.error")
                .tag("field", field != null ? field : "UNKNOWN")
                .description("Number of validation errors")
                .register(meterRegistry)
                .increment();
    }
    
    // ==================== CACHE METRICS ====================
    
    /**
     * Record cache hit
     */
    public void recordCacheHit(String cacheName) {
        Counter.builder("chat.cache.hit")
                .tag("cache", cacheName != null ? cacheName : "UNKNOWN")
                .description("Number of cache hits")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record cache miss
     */
    public void recordCacheMiss(String cacheName) {
        Counter.builder("chat.cache.miss")
                .tag("cache", cacheName != null ? cacheName : "UNKNOWN")
                .description("Number of cache misses")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record cache eviction
     */
    public void recordCacheEviction(String cacheName) {
        Counter.builder("chat.cache.eviction")
                .tag("cache", cacheName)
                .description("Number of cache evictions")
                .register(meterRegistry)
                .increment();
    }
    
    // ==================== WEBSOCKET METRICS ====================
    
    /**
     * Record WebSocket connection
     */
    public void recordWebSocketConnection() {
        Counter.builder("chat.websocket.connection")
                .description("Number of WebSocket connections")
                .register(meterRegistry)
                .increment();
        
        activeWebSocketConnections.incrementAndGet();
    }
    
    /**
     * Record WebSocket disconnection
     */
    public void recordWebSocketDisconnection() {
        Counter.builder("chat.websocket.disconnection")
                .description("Number of WebSocket disconnections")
                .register(meterRegistry)
                .increment();
        
        activeWebSocketConnections.decrementAndGet();
    }
    
    /**
     * Update active WebSocket connections
     */
    public void updateActiveWebSocketConnections(int count) {
        activeWebSocketConnections.set(count);
        
        Gauge.builder("chat.websocket.active", activeWebSocketConnections, AtomicInteger::get)
                .description("Number of active WebSocket connections")
                .register(meterRegistry);
    }
    
    /**
     * Record WebSocket message sent
     */
    public void recordWebSocketMessageSent() {
        Counter.builder("chat.websocket.message.sent")
                .description("Number of messages sent via WebSocket")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record WebSocket message received
     */
    public void recordWebSocketMessageReceived() {
        Counter.builder("chat.websocket.message.received")
                .description("Number of messages received via WebSocket")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record WebSocket error
     */
    public void recordWebSocketError(String errorType) {
        Counter.builder("chat.websocket.error")
                .tag("type", errorType)
                .description("Number of WebSocket errors")
                .register(meterRegistry)
                .increment();
    }
    
    // ==================== PRESENCE METRICS ====================
    
    /**
     * Record presence update
     */
    public void recordPresenceUpdate(String status) {
        Counter.builder("chat.presence.update")
                .tag("status", status != null ? status : "UNKNOWN")
                .description("Number of presence updates")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record typing indicator
     */
    public void recordTypingIndicator() {
        Counter.builder("chat.typing.indicator")
                .description("Number of typing indicators")
                .register(meterRegistry)
                .increment();
    }
    
    // ==================== MESSAGE QUEUE METRICS ====================
    
    /**
     * Record message published to queue
     */
    public void recordMessagePublished(String queueName) {
        Counter.builder("chat.queue.published")
                .tag("queue", queueName != null ? queueName : "UNKNOWN")
                .description("Number of messages published to queue")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record message consumed from queue
     */
    public void recordMessageConsumed(String queueName) {
        Counter.builder("chat.queue.consumed")
                .tag("queue", queueName)
                .description("Number of messages consumed from queue")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record message sent to DLQ
     */
    public void recordMessageSentToDLQ(String queueName) {
        Counter.builder("chat.queue.dlq")
                .tag("queue", queueName)
                .description("Number of messages sent to DLQ")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record message retry
     */
    public void recordMessageRetry(String queueName, int retryCount) {
        Counter.builder("chat.queue.retry")
                .tag("queue", queueName)
                .tag("retry", String.valueOf(retryCount))
                .description("Number of message retries")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Update queued messages count
     */
    public void updateQueuedMessagesCount(int count) {
        queuedMessages.set(count);
        
        Gauge.builder("chat.queue.size", queuedMessages, AtomicInteger::get)
                .description("Number of queued messages")
                .register(meterRegistry);
    }
    
    /**
     * Record queue processing time
     */
    public void recordQueueProcessingTime(long milliseconds, String queueName) {
        Timer.builder("chat.queue.processing.time")
                .tag("queue", queueName)
                .description("Time to process queue message")
                .register(meterRegistry)
                .record(milliseconds, TimeUnit.MILLISECONDS);
    }
    
    // ==================== DATABASE METRICS ====================
    
    /**
     * Record database query time
     */
    public void recordDatabaseQueryTime(long milliseconds, String operation) {
        Timer.builder("chat.database.query.time")
                .tag("operation", operation != null ? operation : "UNKNOWN")
                .description("Database query execution time")
                .register(meterRegistry)
                .record(milliseconds, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Record database connection acquired
     */
    public void recordDatabaseConnectionAcquired() {
        Counter.builder("chat.database.connection.acquired")
                .description("Number of database connections acquired")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record database connection released
     */
    public void recordDatabaseConnectionReleased() {
        Counter.builder("chat.database.connection.released")
                .description("Number of database connections released")
                .register(meterRegistry)
                .increment();
    }
    
    // ==================== API METRICS ====================
    
    /**
     * Record API request
     */
    public void recordApiRequest(String endpoint, String method, int statusCode) {
        Counter.builder("chat.api.request")
                .tag("endpoint", endpoint != null ? endpoint : "UNKNOWN")
                .tag("method", method != null ? method : "UNKNOWN")
                .tag("status", String.valueOf(statusCode))
                .description("Number of API requests")
                .register(meterRegistry)
                .increment();
    }
    
    /**
     * Record API response time
     */
    public void recordApiResponseTime(long milliseconds, String endpoint) {
        Timer.builder("chat.api.response.time")
                .tag("endpoint", endpoint != null ? endpoint : "UNKNOWN")
                .description("API response time")
                .register(meterRegistry)
                .record(milliseconds, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Record rate limit hit
     */
    public void recordRateLimitHit(String endpoint, String userId) {
        Counter.builder("chat.api.ratelimit.hit")
                .tag("endpoint", endpoint)
                .description("Number of rate limit hits")
                .register(meterRegistry)
                .increment();
    }
}