package com.chatapp.chat_application.shared.exception;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Getter
public class ApplicationException extends RuntimeException {
    
    private final ErrorCode errorCode;
    private final Map<String, Object> metadata;
    private final LocalDateTime timestamp;
    private final String requestId;
    
    public ApplicationException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.metadata = new HashMap<>();
        this.timestamp = LocalDateTime.now();
        this.requestId = null;
    }
    
    public ApplicationException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.metadata = new HashMap<>();
        this.timestamp = LocalDateTime.now();
        this.requestId = null;
    }
    
    public ApplicationException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.metadata = new HashMap<>();
        this.timestamp = LocalDateTime.now();
        this.requestId = null;
    }
    
    public ApplicationException(ErrorCode errorCode, Map<String, Object> metadata) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.metadata = metadata != null ? metadata : new HashMap<>();
        this.timestamp = LocalDateTime.now();
        this.requestId = null;
    }
    
    public ApplicationException(ErrorCode errorCode, String message, Map<String, Object> metadata) {
        super(message);
        this.errorCode = errorCode;
        this.metadata = metadata != null ? metadata : new HashMap<>();
        this.timestamp = LocalDateTime.now();
        this.requestId = null;
    }
    
    public ApplicationException(ErrorCode errorCode, String message, String requestId) {
        super(message);
        this.errorCode = errorCode;
        this.metadata = new HashMap<>();
        this.timestamp = LocalDateTime.now();
        this.requestId = requestId;
    }
    
    public void addMetadata(String key, Object value) {
        this.metadata.put(key, value);
    }
    
    public static ApplicationException of(ErrorCode errorCode) {
        return new ApplicationException(errorCode);
    }
    
    public static ApplicationException of(ErrorCode errorCode, String message) {
        return new ApplicationException(errorCode, message);
    }
    
    public static ApplicationException of(ErrorCode errorCode, Map<String, Object> metadata) {
        return new ApplicationException(errorCode, metadata);
    }
}