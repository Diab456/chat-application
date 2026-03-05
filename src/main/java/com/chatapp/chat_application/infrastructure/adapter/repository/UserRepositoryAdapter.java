package com.chatapp.chat_application.infrastructure.adapter.repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.infrastructure.persistence.document.UserDocument;
import com.chatapp.chat_application.infrastructure.persistence.mapper.UserDocumentMapper;
import com.chatapp.chat_application.infrastructure.persistence.repository.UserMongoRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {
    
    private final UserMongoRepository mongoRepository;
    private final UserDocumentMapper mapper;
    
    @Override
    public User save(User user) {
        UserDocument document = Objects.requireNonNull(mapper.toDocument(user));
        UserDocument saved = mongoRepository.save(document);
        return mapper.toDomain(saved);
    }
    
    @Override
    public Optional<User> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return mongoRepository.findById(id)
                .map(mapper::toDomain);
    }
    
    @Override
    public Optional<User> findByEmail(String email) {
        return mongoRepository.findByEmail(email)
                .map(mapper::toDomain);
    }
    
    @Override
    public Optional<User> findByUsername(String username) {
        return mongoRepository.findByUsername(username)
                .map(mapper::toDomain);
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return mongoRepository.existsByEmail(email);
    }
    
    @Override
    public boolean existsByUsername(String username) {
        return mongoRepository.existsByUsername(username);
    }
    
    @Override
    public List<User> findByIds(List<String> ids) {
        return mongoRepository.findByIdIn(ids).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<User> findAll() {
        return mongoRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
    
    @Override
    public void delete(String id) {
        if (id != null) {
            mongoRepository.deleteById(id);
        }
    }
}