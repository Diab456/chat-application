package com.chatapp.chat_application.domain.exception;

public class InvalidMessageException extends DomainException {
    
    private static final String ERROR_CODE = "INVALID_MESSAGE";
    
    public InvalidMessageException(String reason) {
        super("Invalid message: " + reason, ERROR_CODE);
    }
    
    public InvalidMessageException(String reason, Throwable cause) {
        super("Invalid message: " + reason, ERROR_CODE, cause);
    }
    
    public static InvalidMessageException emptyContent() {
        return new InvalidMessageException("Message content cannot be empty");
    }
    
    public static InvalidMessageException contentTooLong(int maxLength) {
        return new InvalidMessageException("Message content exceeds maximum length of " + maxLength + " characters");
    }
    
    public static InvalidMessageException invalidType(String type) {
        return new InvalidMessageException("Invalid message type: " + type);
    }
    
    public static InvalidMessageException missingRecipient() {
        return new InvalidMessageException("Message recipient is required");
    }
    
    public static InvalidMessageException missingSender() {
        return new InvalidMessageException("Message sender is required");
    }
    
    public static InvalidMessageException missingConversation() {
        return new InvalidMessageException("Message conversation ID is required");
    }
    
    public static InvalidMessageException invalidFileAttachment(String reason) {
        return new InvalidMessageException("Invalid file attachment: " + reason);
    }
    
    public static InvalidMessageException cannotEditMessage(String reason) {
        return new InvalidMessageException("Cannot edit message: " + reason);
    }
}