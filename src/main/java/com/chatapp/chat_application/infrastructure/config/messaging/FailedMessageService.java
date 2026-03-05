package com.chatapp.chat_application.infrastructure.config.messaging;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

import org.springframework.amqp.core.Message;
import org.springframework.stereotype.Service;

import com.chatapp.chat_application.infrastructure.persistence.document.FailedMessageDocument;
import com.chatapp.chat_application.infrastructure.persistence.repository.FailedMessageMongoRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class FailedMessageService {
    
    private final FailedMessageMongoRepository repository;
    
    /**
     * Save failed message to database
     */
    public FailedMessageDocument saveFailedMessage(
            Message message,
            String queueName,
            Exception exception) {
        
        String messageId = message.getMessageProperties().getMessageId();
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        
        Integer retryCount = (Integer) message.getMessageProperties()
                .getHeaders()
                .getOrDefault("x-retry-count", 0);
        
        FailedMessageDocument failedMessage = FailedMessageDocument.builder()
                .messageId(messageId)
                .queueName(queueName)
                .routingKey(message.getMessageProperties().getReceivedRoutingKey())
                .exchange(message.getMessageProperties().getReceivedExchange())
                .status("FAILED")
                .body(body)
                .headers(new HashMap<>(message.getMessageProperties().getHeaders()))
                .errorMessage(exception.getMessage())
                .stackTrace(getStackTrace(exception))
                .retryCount(retryCount)
                .maxRetries(3)
                .failedAt(LocalDateTime.now())
                .build();
        
        FailedMessageDocument saved = repository.save(failedMessage);
        
        log.error("Saved failed message to database: messageId={}, queueName={}, error={}", 
                messageId, queueName, exception.getMessage());
        
        return saved;
    }
    
    /**
     * Get all failed messages
     */
    public List<FailedMessageDocument> getAllFailed() {
        return repository.findByStatus("FAILED");
    }
    
    /**
     * Get failed messages by queue
     */
    public List<FailedMessageDocument> getFailedByQueue(String queueName) {
        return repository.findByQueueName(queueName);
    }
    
    /**
     * Mark message as resolved
     */
    public void markAsResolved(String id, String resolvedBy, String resolution) {
        repository.findById(id).ifPresent(msg -> {
            msg.setStatus("RESOLVED");
            msg.setResolvedAt(LocalDateTime.now());
            msg.setResolvedBy(resolvedBy);
            msg.setResolution(resolution);
            repository.save(msg);
            
            log.info("Marked message as resolved: id={}, resolvedBy={}, resolution={}", 
                    id, resolvedBy, resolution);
        });
    }
    
    /**
     * Get messages eligible for retry
     */
    public List<FailedMessageDocument> getMessagesForRetry() {
        return repository.findByStatusAndRetryCountLessThan("FAILED", 3);
    }
    
    /**
     * Count failed messages
     */
    public long countFailed() {
        return repository.countByStatus("FAILED");
    }
    
    private String getStackTrace(Exception exception) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        exception.printStackTrace(pw);
        return sw.toString();
    }
}