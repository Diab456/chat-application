package com.chatapp.chat_application.infrastructure.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MongoDBHealthIndicator implements HealthIndicator {
    
    private final MongoTemplate mongoTemplate;
    
    @Override
    public Health health() {
        try {
            // 1. تنفيذ أمر الـ ping للتأكد من استجابة قاعدة البيانات
            Document pingResult = mongoTemplate.executeCommand("{ ping: 1 }");
            
            Object okValue = pingResult.get("ok");
            boolean isOk = false;
            
            // 2. استخدام Pattern Matching (ميزة Java 21) لإزالة التحذير وحل مشكلة الـ Double
            if (okValue instanceof Number number) {
                isOk = number.intValue() == 1;
            }
            
            if (isOk) {
                // 3. جلب معلومات إضافية عن السيرفر في حالة النجاح
                Document stats = mongoTemplate.getDb().runCommand(new Document("serverStatus", 1));
                
                return Health.up()
                        .withDetail("status", "Connected")
                        .withDetail("database", mongoTemplate.getDb().getName())
                        .withDetail("version", getAsString(stats.get("version")))
                        .withDetail("uptime", getAsString(stats.get("uptime")))
                        .build();
            } else {
                return Health.down()
                        .withDetail("status", "Ping failed")
                        .build();
            }
            
        } catch (Exception e) {
            log.error("MongoDB health check failed", e);
            return Health.down()
                    .withDetail("status", "Connection failed")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
    
    // دالة مساعدة لتحويل القيم لنصوص بأمان
    private String getAsString(Object value) {
        if (value == null) {
            return "N/A";
        }
        return String.valueOf(value);
    }
}