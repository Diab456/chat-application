package com.chatapp.chat_application.infrastructure.config.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {
    
    private static final String REQUEST_ID_HEADER = "X-Request-ID";
    private static final String TRACE_ID = "traceId";
    private static final String USER_ID = "userId";
    
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        try {
            // Get or generate request ID
            String requestId = request.getHeader(REQUEST_ID_HEADER);
            if (requestId == null || requestId.isEmpty()) {
                requestId = UUID.randomUUID().toString();
            }
            
            // Add to MDC for logging
            MDC.put(TRACE_ID, requestId);
            
            // Add user ID if available
            String userId = request.getHeader("X-User-ID");
            if (userId != null && !userId.isEmpty()) {
                MDC.put(USER_ID, userId);
            }
            
            // Add to response header
            response.setHeader(REQUEST_ID_HEADER, requestId);
            
            // Log request
            log.info("Incoming request: method={}, uri={}, requestId={}, userId={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    requestId,
                    userId);
            
            long startTime = System.currentTimeMillis();
            
            filterChain.doFilter(request, response);
            
            long duration = System.currentTimeMillis() - startTime;
            
            // Log response
            log.info("Outgoing response: method={}, uri={}, status={}, duration={}ms, requestId={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    duration,
                    requestId);
            
        } finally {
            MDC.clear();
        }
    }
}