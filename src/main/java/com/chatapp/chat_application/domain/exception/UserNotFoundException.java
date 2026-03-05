package com.chatapp.chat_application.domain.exception;


public class UserNotFoundException extends DomainException {
    
    private static final String ERROR_CODE = "USER_NOT_FOUND";
    
    public UserNotFoundException(String userId) {
        super("User not found with ID: " + userId, ERROR_CODE);
    }
    
    public UserNotFoundException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
    
    public static UserNotFoundException byId(String userId) {
        return new UserNotFoundException(userId);
    }
    
    public static UserNotFoundException byUsername(String username) {
        return new UserNotFoundException("User not found with username: " + username);
    }
    
    public static UserNotFoundException byEmail(String email) {
        return new UserNotFoundException("User not found with email: " + email);
    }
}