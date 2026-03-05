package com.chatapp.chat_application.domain;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.model.message.MessageStatus;
import com.chatapp.chat_application.domain.model.message.MessageType;
import com.chatapp.chat_application.domain.service.MessageDomainService;

class MessageDomainServiceTest {
    
    private MessageDomainService messageDomainService;
    
    @BeforeEach
    public void setUp() {
        messageDomainService = new MessageDomainService();
    }
    
    @Test
    void testCreateMessage() {
        Message message = messageDomainService.createMessage(
            "conv123",
            "user123",
            "recipient123",
            "Hello World",
            MessageType.TEXT,
            null
        );
        
        assertNotNull(message);
        assertEquals("conv123", message.getConversationId());
        assertEquals("user123", message.getSenderId());
        assertEquals("recipient123", message.getRecipientId());
        assertEquals("Hello World", message.getContent());
        assertEquals(MessageType.TEXT, message.getType());
        assertEquals(MessageStatus.PENDING, message.getStatus());
        assertNotNull(message.getCreatedAt());
    }
    
    @Test
    void testMarkAsDelivered() {
        Message message = Message.builder()
            .id("msg123")
            .conversationId("conv123")
            .senderId("user123")
            .content("Test")
            .type(MessageType.TEXT)
            .status(MessageStatus.SENT)
            .createdAt(LocalDateTime.now())
            .build();
        
        messageDomainService.markAsDelivered(message);
        
        assertEquals(MessageStatus.DELIVERED, message.getStatus());
        assertNotNull(message.getDeliveredAt());
    }
    
    @Test
    void testMarkAsRead() {
        Message message = Message.builder()
            .id("msg123")
            .conversationId("conv123")
            .senderId("user123")
            .content("Test")
            .type(MessageType.TEXT)
            .status(MessageStatus.DELIVERED)
            .createdAt(LocalDateTime.now())
            .build();
        
        messageDomainService.markAsRead(message);
        
        assertEquals(MessageStatus.READ, message.getStatus());
        assertNotNull(message.getReadAt());
    }
    
    @Test
    void testUpdateContent() {
        Message message = Message.builder()
            .id("msg123")
            .conversationId("conv123")
            .senderId("user123")
            .content("Original")
            .type(MessageType.TEXT)
            .status(MessageStatus.SENT)
            .createdAt(LocalDateTime.now())
            .build();
        
        messageDomainService.updateContent(message, "Updated");
        
        assertEquals("Updated", message.getContent());
        assertTrue(message.isEdited());
        assertNotNull(message.getEditedAt());
    }
    
    @Test
    void testCanEdit() {
        Message message = Message.builder()
            .id("msg123")
            .conversationId("conv123")
            .senderId("user123")
            .content("Test")
            .type(MessageType.TEXT)
            .status(MessageStatus.SENT)
            .createdAt(LocalDateTime.now())
            .build();
        
        assertTrue(messageDomainService.canEdit(message, "user123"));
        assertFalse(messageDomainService.canEdit(message, "user456"));
    }
}