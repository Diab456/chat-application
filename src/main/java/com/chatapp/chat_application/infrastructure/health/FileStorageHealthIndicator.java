package com.chatapp.chat_application.infrastructure.health;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class FileStorageHealthIndicator implements HealthIndicator {
    
    @Value("${app.file-storage.upload-dir:/tmp/chat-uploads}")
    private String uploadDir;
    
    @Override
    public Health health() {
        try {
            Path uploadPath = Paths.get(uploadDir);
            
            // Check if directory exists
            if (!Files.exists(uploadPath)) {
                return Health.down()
                        .withDetail("status", "Upload directory does not exist")
                        .withDetail("path", uploadDir)
                        .build();
            }
            
            // Check if writable
            if (!Files.isWritable(uploadPath)) {
                return Health.down()
                        .withDetail("status", "Upload directory is not writable")
                        .withDetail("path", uploadDir)
                        .build();
            }
            
            // Get disk space info
            File uploadFile = uploadPath.toFile();
            long totalSpace = uploadFile.getTotalSpace();
            long freeSpace = uploadFile.getFreeSpace();
            long usableSpace = uploadFile.getUsableSpace();
            
            double usedPercentage = ((double) (totalSpace - freeSpace) / totalSpace) * 100;
            
            // Warning if disk usage > 80%
            if (usedPercentage > 80) {
                return Health.up()
                        .withDetail("status", "UP with warnings")
                        .withDetail("warning", "Disk usage above 80%")
                        .withDetail("path", uploadDir)
                        .withDetail("totalSpace", formatBytes(totalSpace))
                        .withDetail("freeSpace", formatBytes(freeSpace))
                        .withDetail("usableSpace", formatBytes(usableSpace))
                        .withDetail("usedPercentage", String.format("%.2f%%", usedPercentage))
                        .build();
            }
            
            return Health.up()
                    .withDetail("status", "Storage accessible")
                    .withDetail("path", uploadDir)
                    .withDetail("totalSpace", formatBytes(totalSpace))
                    .withDetail("freeSpace", formatBytes(freeSpace))
                    .withDetail("usableSpace", formatBytes(usableSpace))
                    .withDetail("usedPercentage", String.format("%.2f%%", usedPercentage))
                    .build();
            
        } catch (Exception e) {
            log.error("File storage health check failed", e);
            return Health.down()
                    .withDetail("status", "Storage check failed")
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