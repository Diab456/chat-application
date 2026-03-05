package com.chatapp.chat_application.infrastructure.config.database;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

@Configuration
public class MongoConnectionPoolConfig {
    
    @Value("${spring.data.mongodb.uri:mongodb://chatuser:chatpass123@localhost:27017/chatapp?authSource=admin}")
    private String mongoUri;
    
    @Bean
    public MongoClient mongoClient() {
        ConnectionString connectionString = new ConnectionString(mongoUri);
        
        MongoClientSettings mongoClientSettings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .applyToConnectionPoolSettings(builder -> 
                    builder.maxSize(100)
                           .minSize(10)
                           .maxWaitTime(2, TimeUnit.MINUTES)
                           .maxConnectionIdleTime(0, TimeUnit.MILLISECONDS)
                           .maxConnectionLifeTime(0, TimeUnit.MILLISECONDS)
                )
                .applyToSocketSettings(builder ->
                    builder.connectTimeout(10, TimeUnit.SECONDS)
                           .readTimeout(30, TimeUnit.SECONDS)
                )
                .build();
        
        return MongoClients.create(mongoClientSettings);
    }
}