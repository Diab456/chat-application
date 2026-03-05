package com.chatapp.chat_application.infrastructure.adapter.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.infrastructure.persistence.document.MessageDocument;
import com.chatapp.chat_application.infrastructure.persistence.mapper.MessageDocumentMapper;
import com.chatapp.chat_application.infrastructure.persistence.repository.MessageMongoRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MessageRepositoryAdapter implements MessageRepositoryPort {
    
    private final MessageMongoRepository mongoRepository;
    private final MessageDocumentMapper mapper;
    
    @Override
    public Message save(Message message) {
        MessageDocument document = Objects.requireNonNull(mapper.toDocument(message));
        MessageDocument saved = mongoRepository.save(document);
        return mapper.toDomain(saved);
    }
    
    @Override
    public Optional<Message> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return mongoRepository.findById(id)
                .map(mapper::toDomain);
    }
    
    @Override
    public List<Message> findByConversationId(String conversationId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return mongoRepository.findByConversationIdOrderByCreatedAtDesc(conversationId, pageable).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
    
    @Override
    public long countByConversationId(String conversationId) {
        return mongoRepository.countByConversationId(conversationId);
    }
    
    @Override
    public List<Message> findUnreadByConversationAndRecipient(String conversationId, String recipientId) {
        return mongoRepository.findByConversationIdAndRecipientIdAndStatusNot(conversationId, recipientId, "READ").stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Message> saveAll(List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            return Collections.emptyList();
        }
        List<MessageDocument> documents = messages.stream()
                .map(mapper::toDocument)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        if (documents.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<MessageDocument> saved = new ArrayList<>();
        mongoRepository.saveAll(documents).forEach(saved::add);
        
        return saved.stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
    
    @Override
    public long deleteByConversationId(String conversationId) {
        return mongoRepository.deleteByConversationId(conversationId);
    }
    
    @Override
    public void delete(String id) {
        if (id != null) {
            mongoRepository.deleteById(id);
        }
    }
}