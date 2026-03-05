package com.chatapp.chat_application.integration;

import com.chatapp.chat_application.application.dto.request.message.SendMessageRequest;
import com.chatapp.chat_application.application.dto.response.message.MessageResponse;
import com.chatapp.chat_application.application.usecase.message.SendMessageUseCase;
import com.chatapp.chat_application.domain.model.conversation.ConversationType;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.infrastructure.persistence.document.ConversationDocument;
import com.chatapp.chat_application.infrastructure.persistence.document.UserDocument;
import com.chatapp.chat_application.infrastructure.persistence.repository.ConversationMongoRepository;
import com.chatapp.chat_application.infrastructure.persistence.repository.MessageMongoRepository;
import com.chatapp.chat_application.infrastructure.persistence.repository.UserMongoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class MessageFlowIntegrationTest {

    @Autowired
    private SendMessageUseCase sendMessageUseCase;

    @Autowired
    private UserMongoRepository userRepository;

    @Autowired
    private ConversationMongoRepository conversationRepository;

    @Autowired
    private MessageMongoRepository messageRepository;

    private UserDocument savedSender;
    private ConversationDocument savedConversation;

    @BeforeEach
    public void setUp() {
        messageRepository.deleteAll();
        conversationRepository.deleteAll();
        userRepository.deleteAll();

        UserDocument sender = new UserDocument();
        sender.setUsername("sender");
        sender.setEmail("sender@test.com");
        sender.setPassword("password");
        sender.setStatus(UserStatus.ONLINE.name());
        sender.setCreatedAt(LocalDateTime.now());

        UserDocument recipient = new UserDocument();
        recipient.setUsername("recipient");
        recipient.setEmail("recipient@test.com");
        recipient.setPassword("password");
        recipient.setStatus(UserStatus.ONLINE.name());
        recipient.setCreatedAt(LocalDateTime.now());

        savedSender = userRepository.save(sender);
        UserDocument savedRecipient = userRepository.save(recipient);

        ConversationDocument conversation = new ConversationDocument();
        conversation.setType(ConversationType.PRIVATE.name());
        conversation.setParticipants(Arrays.asList(savedSender.getId(), savedRecipient.getId()));
        conversation.setCreatedAt(LocalDateTime.now());

        savedConversation = conversationRepository.save(conversation);
    }

    @AfterEach
    public void tearDown() {
        messageRepository.deleteAll();
        conversationRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void testSendMessageFlow() {
        SendMessageRequest request = SendMessageRequest.builder()
                .conversationId(savedConversation.getId())
                .senderId(savedSender.getId())
                .content("Hello Integration Test")
                .type("TEXT")
                .build();

        MessageResponse response = sendMessageUseCase.execute(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("Hello Integration Test", response.getContent());
        assertEquals(savedSender.getId(), response.getSenderId());
        assertEquals(savedConversation.getId(), response.getConversationId());
    }
}