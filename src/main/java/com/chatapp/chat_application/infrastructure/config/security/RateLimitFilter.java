package com.chatapp.chat_application.infrastructure.config.security;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {
    
    private final RateLimitConfig rateLimitConfig;
    
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        String path = request.getRequestURI();
        String clientId = getClientId(request);
        
        RateLimitConfig.BucketType bucketType = determineBucketType(path);
        
        if (bucketType != null) {
            Bucket bucket = rateLimitConfig.resolveBucket(clientId, bucketType);
            ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
            
            if (probe.isConsumed()) {
                response.addHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
                filterChain.doFilter(request, response);
            } else {
                long waitForRefill = probe.getNanosToWaitForRefill() / 1_000_000_000;
                
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.addHeader("X-Rate-Limit-Retry-After-Seconds", String.valueOf(waitForRefill));
                response.getWriter().write("Too many requests - please try again later");
                
                log.warn("Rate limit exceeded for client: {} on path: {}", clientId, path);
            }
        } else {
            filterChain.doFilter(request, response);
        }
    }
    
    private String getClientId(HttpServletRequest request) {
        String userId = request.getHeader("X-User-ID");
        if (userId != null && !userId.isEmpty()) {
            return "user:" + userId;
        }
        
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        
        return "ip:" + ip;
    }
    
    private RateLimitConfig.BucketType determineBucketType(String path) {
        if (path.contains("/auth/login") || path.contains("/auth/register")) {
            return RateLimitConfig.BucketType.LOGIN;
        }
        if (path.contains("/messages")) {
            return RateLimitConfig.BucketType.MESSAGE;
        }
        if (path.startsWith("/api/")) {
            return RateLimitConfig.BucketType.API;
        }
        return null;
    }
}