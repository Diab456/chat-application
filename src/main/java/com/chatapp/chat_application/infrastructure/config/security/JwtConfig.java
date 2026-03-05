package com.chatapp.chat_application.infrastructure.config.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.jwt")
public class JwtConfig {
    private String secret;
    private Long expiration;
    private Long refreshExpiration;

    public Long getAccessTokenExpiration() {
        return expiration;
    }

    public Long getRefreshTokenExpiration() {
        return refreshExpiration;
    }
}