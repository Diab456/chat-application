package com.chatapp.chat_application;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.data.mongodb.auto-index-creation=false",
    "spring.rabbitmq.host=localhost",
    "spring.rabbitmq.port=5672",
    "spring.redis.host=localhost",
    "spring.redis.port=6379"
})
class ChatApplicationTests {

    @Test
    void contextLoads() {
    }

}