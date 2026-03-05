package com.chatapp.chat_application.domain.exception;


public class MessageDeliveryException extends DomainException {
    
    private static final String ERROR_CODE = "MESSAGE_DELIVERY_FAILED";
    
    private final String messageId;
    private final String recipientId;
    
    public MessageDeliveryException(String messageId, String recipientId, String reason) {
        super("Failed to deliver message " + messageId + " to recipient " + recipientId + ": " + reason, ERROR_CODE);
        this.messageId = messageId;
        this.recipientId = recipientId;
    }
    
    public MessageDeliveryException(String messageId, String recipientId, String reason, Throwable cause) {
        super("Failed to deliver message " + messageId + " to recipient " + recipientId + ": " + reason, ERROR_CODE, cause);
        this.messageId = messageId;
        this.recipientId = recipientId;
    }
    
    public String getMessageId() {
        return messageId;
    }
    
    public String getRecipientId() {
        return recipientId;
    }
    
    public static MessageDeliveryException recipientOffline(String messageId, String recipientId) {
        return new MessageDeliveryException(messageId, recipientId, "Recipient is offline");
    }
    
    public static MessageDeliveryException recipientNotFound(String messageId, String recipientId) {
        return new MessageDeliveryException(messageId, recipientId, "Recipient not found");
    }
    
    public static MessageDeliveryException queueFull(String messageId, String recipientId) {
        return new MessageDeliveryException(messageId, recipientId, "Message queue is full");
    }
    
    public static MessageDeliveryException timeout(String messageId, String recipientId) {
        return new MessageDeliveryException(messageId, recipientId, "Delivery timeout");
    }
}