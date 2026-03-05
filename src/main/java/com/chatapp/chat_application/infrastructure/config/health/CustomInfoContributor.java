package com.chatapp.chat_application.infrastructure.config.health;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

@Component
public class CustomInfoContributor implements InfoContributor {
    
    private static final LocalDateTime START_TIME = LocalDateTime.now();
    
    @Override
    public void contribute(Info.Builder builder) {
        Map<String, Object> details = new HashMap<>();
        
        // Application details
        details.put("startTime", START_TIME.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        details.put("uptime", getUptime());
        details.put("features", getEnabledFeatures());
        details.put("contact", Map.of(
            "email", "support@chatapp.com",
            "website", "https://chatapp.com"
        ));
        
        builder.withDetails(details);
    }
    
    private String getUptime() {
        long uptimeSeconds = java.time.Duration.between(START_TIME, LocalDateTime.now()).getSeconds();
        long days = uptimeSeconds / 86400;
        long hours = (uptimeSeconds % 86400) / 3600;
        long minutes = (uptimeSeconds % 3600) / 60;
        long seconds = uptimeSeconds % 60;
        
        return String.format("%dd %dh %dm %ds", days, hours, minutes, seconds);
    }
    
    private Map<String, Boolean> getEnabledFeatures() {
        Map<String, Boolean> features = new HashMap<>();
        features.put("realTimeChat", true);
        features.put("groupChat", true);
        features.put("fileUpload", true);
        features.put("voiceMessages", false);
        features.put("videoCall", false);
        features.put("encryption", true);
        features.put("presence", true);
        features.put("typingIndicators", true);
        features.put("messageReactions", false);
        
        return features;
    }
}