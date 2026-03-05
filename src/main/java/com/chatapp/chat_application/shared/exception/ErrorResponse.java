package com.chatapp.chat_application.shared.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    
    private String code;
    private String message;
    private LocalDateTime timestamp;
    private String path;
    private String requestId;
    private Map<String, Object> metadata;
    private Map<String, String> fieldErrors;
    private String traceId;
    
    public static ErrorResponse from(ApplicationException exception, String path, String requestId) {
        return ErrorResponse.builder()
                .code(exception.getErrorCode().getCode())
                .message(exception.getMessage())
                .timestamp(exception.getTimestamp())
                .path(path)
                .requestId(requestId)
                .metadata(exception.getMetadata())
                .build();
    }
    
    public static ErrorResponse from(ErrorCode errorCode, String path, String requestId) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .timestamp(LocalDateTime.now())
                .path(path)
                .requestId(requestId)
                .build();
    }
}