package com.chatapp.chat_application.domain.exception;


public class ConversationNotFoundException extends DomainException {
    
    private static final String ERROR_CODE = "CONVERSATION_NOT_FOUND";
    
    public ConversationNotFoundException(String conversationId) {
        super("Conversation not found with ID: " + conversationId, ERROR_CODE);
    }
    
    public ConversationNotFoundException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
    
    public static ConversationNotFoundException byId(String conversationId) {
        return new ConversationNotFoundException(conversationId);
    }
    
    public static ConversationNotFoundException forParticipants(String userId1, String userId2) {
        return new ConversationNotFoundException(
            "Conversation not found between users: " + userId1 + " and " + userId2
        );
    }
}