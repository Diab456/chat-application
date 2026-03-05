package com.chatapp.chat_application.infrastructure.adapter.repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.chatapp.chat_application.application.port.out.FileRepositoryPort;
import com.chatapp.chat_application.domain.model.file.FileMetadata;
import com.chatapp.chat_application.infrastructure.persistence.document.FileMetadataDocument;
import com.chatapp.chat_application.infrastructure.persistence.mapper.FileMetadataDocumentMapper;
import com.chatapp.chat_application.infrastructure.persistence.repository.FileMetadataMongoRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class FileRepositoryAdapter implements FileRepositoryPort {
    
    private final FileMetadataMongoRepository mongoRepository;
    private final FileMetadataDocumentMapper mapper;
    
    @Override
    public FileMetadata save(FileMetadata fileMetadata) {
        FileMetadataDocument document = Objects.requireNonNull(mapper.toDocument(fileMetadata));
        FileMetadataDocument saved = mongoRepository.save(document);
        return mapper.toDomain(saved);
    }
    
    @Override
    public Optional<FileMetadata> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return mongoRepository.findById(id)
                .map(mapper::toDomain);
    }
    
    @Override
    public List<FileMetadata> findByConversationId(String conversationId) {
        return mongoRepository.findByConversationId(conversationId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<FileMetadata> findByUploadedBy(String userId) {
        return mongoRepository.findByUploadedBy(userId).stream()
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