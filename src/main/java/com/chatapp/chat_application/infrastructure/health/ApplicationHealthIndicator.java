package com.chatapp.chat_application.infrastructure.health;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.ThreadMXBean;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.infrastructure.persistence.repository.FailedMessageMongoRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApplicationHealthIndicator implements HealthIndicator {
    
    private final FailedMessageMongoRepository failedMessageRepository;
    
    @Override
    public Health health() {
        try {
            // Memory check
            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
            
            long maxMemory = heapUsage.getMax();
            long usedMemory = heapUsage.getUsed();
            double memoryUsagePercent = (double) usedMemory / maxMemory * 100;
            
            // Thread check
            ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
            int threadCount = threadBean.getThreadCount();
            int peakThreadCount = threadBean.getPeakThreadCount();
            
            // Failed messages check
            long failedMessagesCount = failedMessageRepository.countByStatus("FAILED");
            
            Health.Builder builder = Health.up();
            
            // Warnings
            if (memoryUsagePercent > 80) {
                builder.withDetail("warning", "Memory usage above 80%");
            }
            
            if (failedMessagesCount > 100) {
                builder.withDetail("warning", "High number of failed messages");
            }
            
            return builder
                    .withDetail("status", "Application running")
                    .withDetail("memoryUsage", String.format("%.2f%%", memoryUsagePercent))
                    .withDetail("usedMemory", formatBytes(usedMemory))
                    .withDetail("maxMemory", formatBytes(maxMemory))
                    .withDetail("threadCount", threadCount)
                    .withDetail("peakThreadCount", peakThreadCount)
                    .withDetail("failedMessages", failedMessagesCount)
                    .build();
            
        } catch (Exception e) {
            log.error("Application health check failed", e);
            return Health.down()
                    .withDetail("status", "Health check failed")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
    
    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char pre = "KMGTPE".charAt(exp - 1);
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), pre);
    }
}