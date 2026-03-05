package com.chatapp.chat_application.application.exception;

import com.chatapp.chat_application.shared.exception.ApplicationException;
import com.chatapp.chat_application.shared.exception.ErrorCode;

public class FileUploadException extends ApplicationException {
    
    public FileUploadException(String message) {
        super(ErrorCode.FILE_TOO_LARGE, message);
    }
    
    public FileUploadException(String message, Throwable cause) {
        super(ErrorCode.FILE_TOO_LARGE, message, cause);
    }
}