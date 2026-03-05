package com.chatapp.chat_application.application.usecase.message;

import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.domain.event.MessageReadEvent;
import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.service.MessageDomainService;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BatchMarkMessagesAsReadUseCase {
    
    private final MessageRepositoryPort messageRepository;
    private final MessageQueuePort messageQueue;
    private final MessageDomainService messageDomainService;
    
    @Transactional
    @Timed(value = "message.batch.mark.read", description = "Time to batch mark messages as read")
    public void execute(String conversationId, String userId) {
        log.info("Batch marking messages as read for conversation: {} and user: {}", conversationId, userId);
        
        // Find all unread messages
        List<Message> unreadMessages = messageRepository
                .findUnreadByConversationAndRecipient(conversationId, userId);
        
        if (unreadMessages.isEmpty()) {
            log.debug("No unread messages found");
            return;
        }
        
        // Batch mark as read
        messageDomainService.markMessagesAsRead(unreadMessages);
        
        // Batch save
        List<Message> updatedMessages = messageRepository.saveAll(unreadMessages);
        
        log.info("Marked {} messages as read", updatedMessages.size());
        
        // Publish events in batch
        List<MessageReadEvent> events = updatedMessages.stream()
                .map(message -> MessageReadEvent.create(
                        message.getId(),
                        message.getConversationId(),
                        message.getSenderId(),
                        userId
                ))
                .collect(Collectors.toList());
        
        // Send batch notification
        events.forEach(messageQueue::publishMessageReadEvent);
    }
}