package com.chatapp.chat_application.domain;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.ConversationType;
import com.chatapp.chat_application.domain.service.ConversationDomainService;

class ConversationDomainServiceTest {
    
    @Test
    void testCreatePrivateConversation() {
        ConversationDomainService conversationDomainService = new ConversationDomainService();
        
        Conversation conversation = conversationDomainService.createPrivateConversation(
            "user1",
            "user2"
        );
        
        assertNotNull(conversation);
        assertEquals(ConversationType.PRIVATE, conversation.getType());
        assertEquals(2, conversation.getParticipants().size());
        assertTrue(conversation.hasParticipant("user1"));
        assertTrue(conversation.hasParticipant("user2"));
        assertNotNull(conversation.getCreatedAt());
    }
    
    @Test
    void testCreateGroupConversation() {
        ConversationDomainService conversationDomainService = new ConversationDomainService();
        List<String> participants = Arrays.asList("user1", "user2", "user3");
        
        Conversation conversation = conversationDomainService.createGroupConversation(
            "Test Group",
            "user1",
            participants
        );
        
        assertNotNull(conversation);
        assertEquals(ConversationType.GROUP, conversation.getType());
        assertEquals("Test Group", conversation.getGroupName());
        assertEquals("user1", conversation.getCreatedBy());
        assertEquals(3, conversation.getParticipants().size());
    }
    
    @Test
    void testAddParticipant() {
        ConversationDomainService conversationDomainService = new ConversationDomainService();
        
        Conversation conversation = Conversation.builder()
            .id("conv123")
            .type(ConversationType.GROUP)
            .participants(Arrays.asList("user1", "user2"))
            .build();
        
        conversationDomainService.addParticipant(conversation, "user3");
        
        assertEquals(3, conversation.getParticipants().size());
        assertTrue(conversation.hasParticipant("user3"));
    }
    
    @Test
    void testRemoveParticipant() {
        ConversationDomainService conversationDomainService = new ConversationDomainService();
        
        Conversation conversation = Conversation.builder()
            .id("conv123")
            .type(ConversationType.GROUP)
            .participants(Arrays.asList("user1", "user2", "user3"))
            .build();
        
        conversationDomainService.removeParticipant(conversation, "user3");
        
        assertEquals(2, conversation.getParticipants().size());
        assertFalse(conversation.hasParticipant("user3"));
    }
    
    @Test
    void testArchiveConversation() {
        ConversationDomainService conversationDomainService = new ConversationDomainService();
        
        Conversation conversation = Conversation.builder()
            .id("conv123")
            .type(ConversationType.PRIVATE)
            .participants(Arrays.asList("user1", "user2"))
            .archived(false)
            .build();
        
        conversationDomainService.archive(conversation);
        
        assertTrue(conversation.isArchived());
    }
    
    @Test
    void testMuteConversation() {
        ConversationDomainService conversationDomainService = new ConversationDomainService();
        
        Conversation conversation = Conversation.builder()
            .id("conv123")
            .type(ConversationType.PRIVATE)
            .participants(Arrays.asList("user1", "user2"))
            .muted(false)
            .build();
        
        conversationDomainService.mute(conversation);
        
        assertTrue(conversation.isMuted());
    }
}