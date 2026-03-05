package com.chatapp.chat_application.infrastructure.config.observability;

import com.chatapp.chat_application.shared.metrics.CustomMetrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class MetricsAspect {
    
    private final CustomMetrics customMetrics;
    
    /**
     * Measure execution time for repository methods
     */
    @Around("execution(* com.chatapp.chat_application.infrastructure.adapter.repository.*.*(..))")
    public Object measureRepositoryMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            
            long duration = System.currentTimeMillis() - startTime;
            String methodName = joinPoint.getSignature().getName();
            
            customMetrics.recordDatabaseQueryTime(duration, methodName);
            
            if (duration > 500) {
                log.warn("Slow repository method: {} - {}ms", methodName, duration);
            }
            
            return result;
            
        } catch (Exception e) {
            customMetrics.recordError("repository_error");
            throw e;
        }
    }
    
    /**
     * Measure execution time for use case methods
     */
    @Around("execution(* com.chatapp.chat_application.application.usecase..*.*(..))")
    public Object measureUseCaseMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            
            long duration = System.currentTimeMillis() - startTime;
            
            if (duration > 1000) {
                String methodName = joinPoint.getSignature().toShortString();
                log.warn("Slow use case: {} - {}ms", methodName, duration);
            }
            
            return result;
            
        } catch (Exception e) {
            customMetrics.recordError("usecase_error");
            throw e;
        }
    }
}