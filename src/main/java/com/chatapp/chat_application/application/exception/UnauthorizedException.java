package com.chatapp.chat_application.application.exception;

import com.chatapp.chat_application.shared.exception.ApplicationException;
import com.chatapp.chat_application.shared.exception.ErrorCode;

public class UnauthorizedException extends ApplicationException {
    
    public UnauthorizedException(String message) {
        super(ErrorCode.UNAUTHORIZED_ACCESS, message);
    }
    
    public UnauthorizedException(String message, Throwable cause) {
        super(ErrorCode.UNAUTHORIZED_ACCESS, message, cause);
    }
}