package com.chatapp.chat_application.infrastructure;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.model.message.MessageStatus;
import com.chatapp.chat_application.domain.model.message.MessageType;
import com.chatapp.chat_application.infrastructure.adapter.repository.MessageRepositoryAdapter;
import com.chatapp.chat_application.infrastructure.persistence.document.MessageDocument;
import com.chatapp.chat_application.infrastructure.persistence.mapper.MessageDocumentMapper;
import com.chatapp.chat_application.infrastructure.persistence.repository.MessageMongoRepository;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class MessageRepositoryAdapterTest {
    
    @Mock
    private MessageMongoRepository mongoRepository;
    
    @Mock
    private MessageDocumentMapper mapper;
    
    @InjectMocks
    private MessageRepositoryAdapter messageRepositoryAdapter;
    
    @BeforeEach
    public void setUp() {
    }
    
    @Test
    void testSave() {
        Message message = Message.builder()
                .id("msg123")
                .conversationId("conv123")
                .senderId("user1")
                .content("Hello")
                .type(MessageType.TEXT)
                .status(MessageStatus.SENT)
                .createdAt(LocalDateTime.now())
                .build();
        
        MessageDocument document = new MessageDocument();
        document.setId("msg123");
        document.setContent("Hello");
        
        when(mapper.toDocument(any(Message.class))).thenReturn(document);
        when(mongoRepository.save(any(MessageDocument.class))).thenReturn(document);
        when(mapper.toDomain(any(MessageDocument.class))).thenReturn(message);
        
        Message result = messageRepositoryAdapter.save(message);
        
        assertNotNull(result);
        assertEquals("msg123", result.getId());
        verify(mongoRepository).save(any(MessageDocument.class));
    }
    
    @Test
    void testFindById() {
        String messageId = "msg123";
        
        MessageDocument document = new MessageDocument();
        document.setId(messageId);
        
        Message message = Message.builder()
                .id(messageId)
                .content("Hello")
                .build();
        
        when(mongoRepository.findById(messageId)).thenReturn(Optional.of(document));
        when(mapper.toDomain(any(MessageDocument.class))).thenReturn(message);
        
        Optional<Message> result = messageRepositoryAdapter.findById(messageId);
        
        assertTrue(result.isPresent());
        assertEquals(messageId, result.get().getId());
        verify(mongoRepository).findById(messageId);
    }
    
    @Test
    void testFindByConversationId() {
        String conversationId = "conv123";
        int page = 0;
        int size = 10;
        
        MessageDocument doc1 = new MessageDocument();
        doc1.setId("msg1");
        
        MessageDocument doc2 = new MessageDocument();
        doc2.setId("msg2");
        
        Message msg1 = Message.builder().id("msg1").build();
        Message msg2 = Message.builder().id("msg2").build();
        
        when(mongoRepository.findByConversationIdOrderByCreatedAtDesc(eq(conversationId), any(PageRequest.class)))
                .thenReturn(Arrays.asList(doc1, doc2));
        when(mapper.toDomain(any(MessageDocument.class))).thenReturn(msg1).thenReturn(msg2);
        
        List<Message> result = messageRepositoryAdapter.findByConversationId(conversationId, page, size);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mongoRepository).findByConversationIdOrderByCreatedAtDesc(eq(conversationId), any(PageRequest.class));
    }
    
    @Test
    void testCountByConversationId() {
        String conversationId = "conv123";
        
        when(mongoRepository.countByConversationId(conversationId)).thenReturn(5L);
        
        long result = messageRepositoryAdapter.countByConversationId(conversationId);
        
        assertEquals(5L, result);
        verify(mongoRepository).countByConversationId(conversationId);
    }
    
    @Test
    void testDeleteByConversationId() {
        String conversationId = "conv123";
        
        when(mongoRepository.deleteByConversationId(conversationId)).thenReturn(3L);
        
        long result = messageRepositoryAdapter.deleteByConversationId(conversationId);
        
        assertEquals(3L, result);
        verify(mongoRepository).deleteByConversationId(conversationId);
    }
    
    @Test
    void testDelete() {
        String messageId = "msg123";
        
        messageRepositoryAdapter.delete(messageId);
        
        verify(mongoRepository).deleteById(messageId);
    }
}