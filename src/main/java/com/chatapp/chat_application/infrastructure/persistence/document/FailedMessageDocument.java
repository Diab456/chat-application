package com.chatapp.chat_application.infrastructure.persistence.document;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "failed_messages")
public class FailedMessageDocument {
    
    @Id
    private String id;
    
    @Indexed
    private String messageId;
    
    @Indexed
    private String queueName;
    
    private String routingKey;
    private String exchange;
    
    @Indexed
    private String status; // PENDING, RETRYING, FAILED, RESOLVED
    
    private String body;
    private Map<String, Object> headers;
    
    private String errorMessage;
    private String stackTrace;
    
    private Integer retryCount;
    private Integer maxRetries;
    
    @Indexed
    private LocalDateTime failedAt;
    
    private LocalDateTime lastRetryAt;
    private LocalDateTime resolvedAt;
    
    private String resolvedBy; // user ID or system
    private String resolution; // MANUAL_RETRY, DISCARDED, AUTO_RECOVERED
}