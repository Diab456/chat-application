package com.chatapp.chat_application.application.usecase.message;

import java.time.LocalDateTime;
import java.util.HashMap;

import org.springframework.stereotype.Service;

import com.chatapp.chat_application.application.dto.request.message.SendMessageRequest;
import com.chatapp.chat_application.application.dto.response.message.MessageResponse;
import com.chatapp.chat_application.application.exception.ValidationException;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.MessageRepositoryPort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.domain.event.MessageSentEvent;
import com.chatapp.chat_application.domain.exception.ConversationNotFoundException;
import com.chatapp.chat_application.domain.exception.InvalidMessageException;
import com.chatapp.chat_application.domain.exception.UserNotFoundException;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.message.Message;
import com.chatapp.chat_application.domain.model.message.MessageStatus;
import com.chatapp.chat_application.domain.model.message.MessageType;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.service.MessageDomainService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SendMessageUseCase {

    private final MessageRepositoryPort messageRepository;
    private final ConversationRepositoryPort conversationRepository;
    private final UserRepositoryPort userRepository;
    private final MessageQueuePort messageQueue;
    private final MessageDomainService messageDomainService;

    public MessageResponse execute(SendMessageRequest request) {
        log.info("Sending message from user {} to conversation {}",
                request.getSenderId(), request.getConversationId());

        validateRequest(request);

        User sender = userRepository.findById(request.getSenderId())
                .orElseThrow(() -> UserNotFoundException.byId(request.getSenderId()));

        Conversation conversation = conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> ConversationNotFoundException.byId(request.getConversationId()));

        if (!conversation.hasParticipant(request.getSenderId())) {
            throw new ValidationException("User is not a participant in this conversation");
        }

        Message message = buildMessage(request, conversation);

        if (!messageDomainService.canSendMessage(message)) {
            throw new InvalidMessageException("Message validation failed");
        }

        Message savedMessage = messageRepository.save(message);

        conversation.updateLastMessage(savedMessage);
        conversationRepository.save(conversation);

        publishMessageEvent(savedMessage, conversation);

        log.info("Message sent successfully with ID: {}", savedMessage.getId());

        return mapToResponse(savedMessage, sender);
    }

    private void validateRequest(SendMessageRequest request) {
        if (request == null) {
            throw new ValidationException("Message request cannot be null");
        }
        if (request.getSenderId() == null || request.getSenderId().trim().isEmpty()) {
            throw new ValidationException("Sender ID is required");
        }
        if (request.getConversationId() == null || request.getConversationId().trim().isEmpty()) {
            throw new ValidationException("Conversation ID is required");
        }
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new ValidationException("Message content is required");
        }
        MessageType messageType = MessageType.fromString(request.getType());
        if (!messageDomainService.isValidMessageContent(request.getContent(), messageType)) {
            throw new InvalidMessageException("Invalid message content for type: " + request.getType());
        }
    }

    private Message buildMessage(SendMessageRequest request, Conversation conversation) {
        MessageType type = MessageType.fromString(request.getType());

        Message.MessageBuilder messageBuilder = Message.builder()
                .conversationId(request.getConversationId())
                .senderId(request.getSenderId())
                .content(request.getContent())
                .type(type)
                .status(MessageStatus.SENT)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .edited(false);

        if (conversation.isPrivateChat()) {
            String recipientId = conversation.getOtherParticipant(request.getSenderId());
            messageBuilder.recipientId(recipientId);
        }

        if (request.getMetadata() != null && !request.getMetadata().isEmpty()) {
            messageBuilder.metadata(new HashMap<>(request.getMetadata()));
        }

        return messageBuilder.build();
    }

    private void publishMessageEvent(Message message, Conversation conversation) {
        MessageSentEvent event = MessageSentEvent.create(
                message.getId(),
                message.getConversationId(),
                message.getSenderId(),
                message.getRecipientId(),
                message.getContent(),
                message.getType().name()
        );
        messageQueue.publishMessageEvent(event);

        for (String participantId : conversation.getParticipants()) {
            if (!participantId.equals(message.getSenderId())) {
                messageQueue.sendToUser(participantId, message);
            }
        }
    }

    private MessageResponse mapToResponse(Message message, User sender) {
        return MessageResponse.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .senderName(sender.getDisplayName())
                .senderAvatar(sender.getAvatar())
                .recipientId(message.getRecipientId())
                .content(message.getContent())
                .type(message.getType().name())
                .status(message.getStatus().name())
                .metadata(message.getMetadata())
                .createdAt(message.getCreatedAt())
                .updatedAt(message.getUpdatedAt())
                .deliveredAt(message.getDeliveredAt())
                .readAt(message.getReadAt())
                .edited(message.isEdited())
                .editedAt(message.getEditedAt())
                .build();
    }
}