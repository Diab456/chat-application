    package com.chatapp.chat_application.application.port.in;

    import com.chatapp.chat_application.application.dto.request.conversation.CreateConversationRequest;
    import com.chatapp.chat_application.application.dto.response.common.PageResponse;
    import com.chatapp.chat_application.application.dto.response.conversation.ConversationResponse;

    public interface ConversationServicePort {
        
        ConversationResponse createConversation(CreateConversationRequest request);
        
        PageResponse<ConversationResponse> getConversations(String userId, int page, int size);
        
        PageResponse<ConversationResponse> getActiveConversations(String userId, int page, int size);
        
        ConversationResponse getConversationDetails(String conversationId, String userId);
        
        void deleteConversation(String conversationId, String userId);
        
        void archiveConversation(String conversationId, String userId);
        
        void unarchiveConversation(String conversationId, String userId);
    }