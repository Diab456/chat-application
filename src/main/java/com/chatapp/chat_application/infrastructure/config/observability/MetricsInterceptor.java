package com.chatapp.chat_application.infrastructure.config.observability;

import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.chatapp.chat_application.shared.metrics.CustomMetrics;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class MetricsInterceptor implements HandlerInterceptor {
    
    private final CustomMetrics customMetrics;
    
    private static final String START_TIME_ATTRIBUTE = "startTime";
    
    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler) {
        
        request.setAttribute(START_TIME_ATTRIBUTE, System.currentTimeMillis());
        return true;
    }
    
    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            @Nullable Exception ex) {
        
        Long startTime = (Long) request.getAttribute(START_TIME_ATTRIBUTE);
        if (startTime != null) {
            long duration = System.currentTimeMillis() - startTime;
            
            String endpoint = request.getRequestURI();
            String method = request.getMethod();
            int statusCode = response.getStatus();
            
            // Record API metrics
            customMetrics.recordApiRequest(endpoint, method, statusCode);
            customMetrics.recordApiResponseTime(duration, endpoint);
            
            // Log slow requests
            if (duration > 1000) {
                log.warn("Slow request detected: {} {} - {}ms - status: {}", 
                        method, endpoint, duration, statusCode);
            }
        }
    }
}