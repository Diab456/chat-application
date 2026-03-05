package com.chatapp.chat_application.infrastructure.adapter.repository;

import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.chatapp.chat_application.application.port.out.GroupChatRepositoryPort;
import com.chatapp.chat_application.domain.model.conversation.GroupChat;
import com.chatapp.chat_application.infrastructure.persistence.document.GroupChatDocument;
import com.chatapp.chat_application.infrastructure.persistence.mapper.GroupChatDocumentMapper;
import com.chatapp.chat_application.infrastructure.persistence.repository.GroupChatMongoRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GroupChatRepositoryAdapter implements GroupChatRepositoryPort {
    
    private final GroupChatMongoRepository mongoRepository;
    private final GroupChatDocumentMapper mapper;
    
    @Override
    public GroupChat save(GroupChat groupChat) {
        GroupChatDocument document = Objects.requireNonNull(mapper.toDocument(groupChat));
        GroupChatDocument saved = mongoRepository.save(document);
        return mapper.toDomain(saved);
    }
    
    @Override
    public Optional<GroupChat> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return mongoRepository.findById(id)
                .map(mapper::toDomain);
    }
    
    @Override
    public Optional<GroupChat> findByConversationId(String conversationId) {
        return mongoRepository.findByConversationId(conversationId)
                .map(mapper::toDomain);
    }
    
    @Override
    public void delete(String id) {
        if (id != null) {
            mongoRepository.deleteById(id);
        }
    }
}