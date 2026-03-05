package com.chatapp.chat_application.application.exception;

import com.chatapp.chat_application.shared.exception.ApplicationException;
import com.chatapp.chat_application.shared.exception.ErrorCode;

public class ValidationException extends ApplicationException {
    
    public ValidationException(String message) {
        super(ErrorCode.VALIDATION_ERROR, message);
    }
    
    public ValidationException(String message, Throwable cause) {
        super(ErrorCode.VALIDATION_ERROR, message, cause);
    }
}