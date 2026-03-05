package com.chatapp.chat_application.api.common;

import java.time.LocalDateTime;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.chatapp.chat_application.application.dto.response.common.ApiResponse;

@RestControllerAdvice(basePackages = "com.chatapp.chat_application.api.rest")
public class ApiResponseWrapper implements ResponseBodyAdvice<Object> {

    private static final String[] EXCLUDED_PATHS = {
        "/v3/api-docs",
        "/swagger-ui",
        "/swagger-resources",
        "/webjars",
        "/actuator",
        "/error"
    };

    @Override
    public boolean supports(@NonNull MethodParameter returnType,
                            @NonNull Class<? extends HttpMessageConverter<?>> converterType) {

        String declaringClass = returnType.getDeclaringClass().getName();

        // Exclude any class NOT from our REST controllers package
        if (!declaringClass.startsWith("com.chatapp.chat_application.api.rest")) {
            return false;
        }

        // Don't wrap if it's already an ApiResponse
        return !returnType.getParameterType().equals(ApiResponse.class);
    }

    @Override
    public Object beforeBodyWrite(@Nullable Object body,
                                  @NonNull MethodParameter returnType,
                                  @NonNull MediaType selectedContentType,
                                  @NonNull Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  @NonNull ServerHttpRequest request,
                                  @NonNull ServerHttpResponse response) {

        // Extra safety: exclude swagger/actuator paths
        String path = request.getURI().getPath();
        for (String excluded : EXCLUDED_PATHS) {
            if (path.startsWith(excluded)) {
                return body;
            }
        }

        if (body instanceof ApiResponse) {
            return body;
        }

        return ApiResponse.builder()
                .success(true)
                .data(body)
                .timestamp(LocalDateTime.now())
                .build();
    }
}