package com.chatapp.chat_application.api.common;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.chatapp.chat_application.domain.exception.ConversationNotFoundException;
import com.chatapp.chat_application.domain.exception.InvalidMessageException;
import com.chatapp.chat_application.domain.exception.MessageDeliveryException;
import com.chatapp.chat_application.domain.exception.UserNotFoundException;
import com.chatapp.chat_application.shared.exception.ErrorCode;
import com.chatapp.chat_application.shared.exception.ErrorResponse;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
@SuppressWarnings("null")
public class EnhancedGlobalExceptionHandler {
    
    private static final String REQUEST_ID_HEADER = "X-Request-ID";
    
    /**
     * Handle ApplicationException (من shared.exception)
     */
    @ExceptionHandler(com.chatapp.chat_application.shared.exception.ApplicationException.class)
    public ResponseEntity<ErrorResponse> handleApplicationException(
            com.chatapp.chat_application.shared.exception.ApplicationException ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        String path = request.getRequestURI();
        
        log.error("Application exception: code={}, message={}, requestId={}, path={}",
                ex.getErrorCode().getCode(),
                ex.getMessage(),
                requestId,
                path,
                ex);
        
        ErrorResponse errorResponse = ErrorResponse.from(ex, path, requestId);
        
        return ResponseEntity
                .status(ex.getErrorCode().getHttpStatus())
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    /**
     * Handle User Not Found Exception
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFoundException(
            UserNotFoundException ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        
        log.error("User not found: message={}, requestId={}", ex.getMessage(), requestId);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorCode.USER_NOT_FOUND.getCode())
                .message(ex.getMessage())
                .timestamp(java.time.LocalDateTime.now())
                .path(request.getRequestURI())
                .requestId(requestId)
                .build();
        
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    /**
     * Handle Conversation Not Found Exception
     */
    @ExceptionHandler(ConversationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleConversationNotFoundException(
            ConversationNotFoundException ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        
        log.error("Conversation not found: message={}, requestId={}", ex.getMessage(), requestId);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorCode.CONVERSATION_NOT_FOUND.getCode())
                .message(ex.getMessage())
                .timestamp(java.time.LocalDateTime.now())
                .path(request.getRequestURI())
                .requestId(requestId)
                .build();
        
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    /**
     * Handle Invalid Message Exception
     */
    @ExceptionHandler(InvalidMessageException.class)
    public ResponseEntity<ErrorResponse> handleInvalidMessageException(
            InvalidMessageException ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        
        log.error("Invalid message: message={}, requestId={}", ex.getMessage(), requestId);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorCode.MESSAGE_EMPTY.getCode())
                .message(ex.getMessage())
                .timestamp(java.time.LocalDateTime.now())
                .path(request.getRequestURI())
                .requestId(requestId)
                .build();
        
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    /**
     * Handle Message Delivery Exception
     */
    @ExceptionHandler(MessageDeliveryException.class)
    public ResponseEntity<ErrorResponse> handleMessageDeliveryException(
            MessageDeliveryException ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        
        log.error("Message delivery failed: message={}, messageId={}, recipientId={}, requestId={}",
                ex.getMessage(),
                ex.getMessageId(),
                ex.getRecipientId(),
                requestId);
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("messageId", ex.getMessageId());
        metadata.put("recipientId", ex.getRecipientId());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorCode.MESSAGE_DELIVERY_FAILED.getCode())
                .message(ex.getMessage())
                .timestamp(java.time.LocalDateTime.now())
                .path(request.getRequestURI())
                .requestId(requestId)
                .metadata(metadata)
                .build();
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    /**
     * Handle Method Argument Not Valid Exception (Bean Validation)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage);
        });
        
        log.error("Validation error: fieldErrors={}, requestId={}", fieldErrors, requestId);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorCode.VALIDATION_ERROR.getCode())
                .message("Validation failed")
                .timestamp(java.time.LocalDateTime.now())
                .path(request.getRequestURI())
                .requestId(requestId)
                .fieldErrors(fieldErrors)
                .build();
        
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    /**
     * Handle Bad Credentials Exception
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        
        log.error("Bad credentials: requestId={}", requestId);
        
        ErrorResponse errorResponse = ErrorResponse.from(
                ErrorCode.INVALID_CREDENTIALS,
                request.getRequestURI(),
                requestId
        );
        
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    /**
     * Handle Access Denied Exception
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        
        log.error("Access denied: requestId={}", requestId);
        
        ErrorResponse errorResponse = ErrorResponse.from(
                ErrorCode.UNAUTHORIZED_ACCESS,
                request.getRequestURI(),
                requestId
        );
        
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    /**
     * Handle JWT Expired Exception
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwt(
            ExpiredJwtException ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        
        log.error("JWT expired: requestId={}", requestId);
        
        ErrorResponse errorResponse = ErrorResponse.from(
                ErrorCode.TOKEN_EXPIRED,
                request.getRequestURI(),
                requestId
        );
        
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    /**
     * Handle JWT Malformed Exception
     */
    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<ErrorResponse> handleMalformedJwt(
            MalformedJwtException ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        
        log.error("JWT malformed: requestId={}", requestId);
        
        ErrorResponse errorResponse = ErrorResponse.from(
                ErrorCode.INVALID_TOKEN,
                request.getRequestURI(),
                requestId
        );
        
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    /**
     * Handle All Other Exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request
    ) {
        String requestId = getRequestId();
        
        log.error("Unexpected error: message={}, requestId={}, exception={}",
                ex.getMessage(),
                requestId,
                ex.getClass().getName(),
                ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorCode.INTERNAL_SERVER_ERROR.getCode())
                .message("An unexpected error occurred")
                .timestamp(java.time.LocalDateTime.now())
                .path(request.getRequestURI())
                .requestId(requestId)
                .build();
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .header(REQUEST_ID_HEADER, requestId)
                .body(errorResponse);
    }
    
    private String getRequestId() {
        try {
            ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            HttpServletRequest request = attributes.getRequest();
            
            String requestId = request.getHeader(REQUEST_ID_HEADER);
            if (requestId == null || requestId.isEmpty()) {
                requestId = UUID.randomUUID().toString();
            }
            
            return requestId;
        } catch (IllegalStateException e) {
            log.debug("No request context available, generating new request ID");
            return UUID.randomUUID().toString();
        }
    }
}