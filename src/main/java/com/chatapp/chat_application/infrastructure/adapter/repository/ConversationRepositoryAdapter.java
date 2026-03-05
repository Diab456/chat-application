package com.chatapp.chat_application.infrastructure.adapter.repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.infrastructure.persistence.document.ConversationDocument;
import com.chatapp.chat_application.infrastructure.persistence.mapper.ConversationDocumentMapper;
import com.chatapp.chat_application.infrastructure.persistence.repository.ConversationMongoRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ConversationRepositoryAdapter implements ConversationRepositoryPort {
    
    private final ConversationMongoRepository mongoRepository;
    private final ConversationDocumentMapper mapper;
    
    @Override
    public Conversation save(Conversation conversation) {
        ConversationDocument document = Objects.requireNonNull(mapper.toDocument(conversation));
        ConversationDocument saved = mongoRepository.save(document);
        return mapper.toDomain(saved);
    }
    
    @Override
    public Optional<Conversation> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return mongoRepository.findById(id)
                .map(mapper::toDomain);
    }
    
    @Override
    public List<Conversation> findByUserId(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return mongoRepository.findByParticipantsContaining(userId, pageable).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
    
    @Override
    public long countByUserId(String userId) {
        return mongoRepository.countByParticipantsContaining(userId);
    }
    
    @Override
    public List<Conversation> findActiveByUserId(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return mongoRepository.findByParticipantsContainingAndArchived(userId, false, pageable).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
    
    @Override
    public long countActiveByUserId(String userId) {
        return mongoRepository.countByParticipantsContainingAndArchived(userId, false);
    }
    
    @Override
    public Optional<Conversation> findByParticipants(String userId1, String userId2) {
        List<String> participants = List.of(userId1, userId2);
        return mongoRepository.findByParticipantsContainingAllAndType(participants, "PRIVATE")
                .map(mapper::toDomain);
    }
    
    @Override
    public void delete(String id) {
        if (id != null) {
            mongoRepository.deleteById(id);
        }
    }
}