package com.chatapp.chat_application.infrastructure.config.web;

import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.Compression;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;

@Configuration
public class CompressionConfig {
    
    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> compressionCustomizer() {
        return factory -> {
            Compression compression = new Compression();
            compression.setEnabled(true);
            compression.setMinResponseSize(DataSize.ofKilobytes(1)); // Compress responses > 1KB
            compression.setMimeTypes(new String[]{
                "application/json",
                "application/xml",
                "text/html",
                "text/xml",
                "text/plain",
                "text/css",
                "application/javascript",
                "application/x-javascript"
            });
            
            factory.setCompression(compression);
        };
    }
}