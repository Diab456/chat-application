package com.chatapp.chat_application.shared.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    
    // Authentication & Authorization Errors (1xxx)
    INVALID_CREDENTIALS("AUTH_1001", "Invalid email or password", HttpStatus.UNAUTHORIZED),
    USER_NOT_FOUND("AUTH_1002", "User not found", HttpStatus.NOT_FOUND),
    EMAIL_ALREADY_EXISTS("AUTH_1003", "Email already exists", HttpStatus.CONFLICT),
    USERNAME_ALREADY_EXISTS("AUTH_1004", "Username already exists", HttpStatus.CONFLICT),
    INVALID_TOKEN("AUTH_1005", "Invalid or expired token", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED("AUTH_1006", "Token has expired", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED_ACCESS("AUTH_1007", "Unauthorized access", HttpStatus.FORBIDDEN),
    INVALID_PASSWORD_FORMAT("AUTH_1008", "Password does not meet requirements", HttpStatus.BAD_REQUEST),
    
    // Message Errors (2xxx)
    MESSAGE_NOT_FOUND("MSG_2001", "Message not found", HttpStatus.NOT_FOUND),
    MESSAGE_TOO_LONG("MSG_2002", "Message exceeds maximum length", HttpStatus.BAD_REQUEST),
    MESSAGE_EMPTY("MSG_2003", "Message content cannot be empty", HttpStatus.BAD_REQUEST),
    CANNOT_EDIT_MESSAGE("MSG_2004", "Message cannot be edited", HttpStatus.FORBIDDEN),
    CANNOT_DELETE_MESSAGE("MSG_2005", "Message cannot be deleted", HttpStatus.FORBIDDEN),
    MESSAGE_DELIVERY_FAILED("MSG_2006", "Failed to deliver message", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_MESSAGE_TYPE("MSG_2007", "Invalid message type", HttpStatus.BAD_REQUEST),
    
    // Conversation Errors (3xxx)
    CONVERSATION_NOT_FOUND("CONV_3001", "Conversation not found", HttpStatus.NOT_FOUND),
    CONVERSATION_ALREADY_EXISTS("CONV_3002", "Conversation already exists", HttpStatus.CONFLICT),
    NOT_CONVERSATION_PARTICIPANT("CONV_3003", "User is not a participant in this conversation", HttpStatus.FORBIDDEN),
    CANNOT_DELETE_CONVERSATION("CONV_3004", "Cannot delete conversation", HttpStatus.FORBIDDEN),
    CONVERSATION_ARCHIVED("CONV_3005", "Conversation is archived", HttpStatus.BAD_REQUEST),
    
    // Group Chat Errors (4xxx)
    GROUP_NOT_FOUND("GROUP_4001", "Group not found", HttpStatus.NOT_FOUND),
    INVALID_GROUP_NAME("GROUP_4002", "Invalid group name", HttpStatus.BAD_REQUEST),
    GROUP_NAME_TOO_LONG("GROUP_4003", "Group name is too long", HttpStatus.BAD_REQUEST),
    MAX_MEMBERS_EXCEEDED("GROUP_4004", "Maximum number of members exceeded", HttpStatus.BAD_REQUEST),
    INSUFFICIENT_MEMBERS("GROUP_4005", "Group must have at least 2 members", HttpStatus.BAD_REQUEST),
    NOT_GROUP_ADMIN("GROUP_4006", "User is not a group admin", HttpStatus.FORBIDDEN),
    NOT_GROUP_MEMBER("GROUP_4007", "User is not a group member", HttpStatus.FORBIDDEN),
    CANNOT_REMOVE_CREATOR("GROUP_4008", "Cannot remove group creator", HttpStatus.FORBIDDEN),
    DUPLICATE_MEMBERS("GROUP_4009", "Duplicate members in group", HttpStatus.BAD_REQUEST),
    
    // File Upload Errors (5xxx)
    FILE_TOO_LARGE("FILE_5001", "File size exceeds maximum limit", HttpStatus.BAD_REQUEST),
    INVALID_FILE_TYPE("FILE_5002", "Invalid file type", HttpStatus.BAD_REQUEST),
    FILE_NOT_FOUND("FILE_5003", "File not found", HttpStatus.NOT_FOUND),
    FILE_UPLOAD_FAILED("FILE_5004", "Failed to upload file", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_CORRUPTED("FILE_5005", "File is corrupted", HttpStatus.BAD_REQUEST),
    MALICIOUS_FILE_DETECTED("FILE_5006", "Malicious content detected in file", HttpStatus.BAD_REQUEST),
    FILE_EXTENSION_MISMATCH("FILE_5007", "File extension does not match content", HttpStatus.BAD_REQUEST),
    DANGEROUS_FILE_TYPE("FILE_5008", "File type not allowed for security reasons", HttpStatus.BAD_REQUEST),
    
    // Presence Errors (6xxx)
    INVALID_PRESENCE_STATUS("PRES_6001", "Invalid presence status", HttpStatus.BAD_REQUEST),
    PRESENCE_UPDATE_FAILED("PRES_6002", "Failed to update presence", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_SESSION_ID("PRES_6003", "Invalid session ID", HttpStatus.BAD_REQUEST),
    
    // Validation Errors (7xxx)
    VALIDATION_ERROR("VAL_7001", "Validation error", HttpStatus.BAD_REQUEST),
    INVALID_INPUT("VAL_7002", "Invalid input", HttpStatus.BAD_REQUEST),
    MISSING_REQUIRED_FIELD("VAL_7003", "Missing required field", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL_FORMAT("VAL_7004", "Invalid email format", HttpStatus.BAD_REQUEST),
    INVALID_USERNAME_FORMAT("VAL_7005", "Invalid username format", HttpStatus.BAD_REQUEST),
    INVALID_ID_FORMAT("VAL_7006", "Invalid ID format", HttpStatus.BAD_REQUEST),
    
    // Rate Limiting Errors (8xxx)
    RATE_LIMIT_EXCEEDED("RATE_8001", "Rate limit exceeded", HttpStatus.TOO_MANY_REQUESTS),
    TOO_MANY_LOGIN_ATTEMPTS("RATE_8002", "Too many login attempts", HttpStatus.TOO_MANY_REQUESTS),
    TOO_MANY_MESSAGES("RATE_8003", "Too many messages sent", HttpStatus.TOO_MANY_REQUESTS),
    
    // System Errors (9xxx)
    INTERNAL_SERVER_ERROR("SYS_9001", "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
    SERVICE_UNAVAILABLE("SYS_9002", "Service temporarily unavailable", HttpStatus.SERVICE_UNAVAILABLE),
    DATABASE_ERROR("SYS_9003", "Database error", HttpStatus.INTERNAL_SERVER_ERROR),
    CACHE_ERROR("SYS_9004", "Cache error", HttpStatus.INTERNAL_SERVER_ERROR),
    MESSAGE_QUEUE_ERROR("SYS_9005", "Message queue error", HttpStatus.INTERNAL_SERVER_ERROR),
    WEBSOCKET_ERROR("SYS_9006", "WebSocket error", HttpStatus.INTERNAL_SERVER_ERROR);
    
    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
    
    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}