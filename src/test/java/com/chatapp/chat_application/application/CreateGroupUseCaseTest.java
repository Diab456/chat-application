package com.chatapp.chat_application.application;

import com.chatapp.chat_application.application.dto.request.group.CreateGroupRequest;
import com.chatapp.chat_application.application.dto.response.group.GroupChatResponse;
import com.chatapp.chat_application.application.port.out.ConversationRepositoryPort;
import com.chatapp.chat_application.application.port.out.GroupChatRepositoryPort;
import com.chatapp.chat_application.application.port.out.MessageQueuePort;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.application.usecase.group.CreateGroupUseCase;
import com.chatapp.chat_application.domain.model.conversation.Conversation;
import com.chatapp.chat_application.domain.model.conversation.ConversationType;
import com.chatapp.chat_application.domain.model.conversation.GroupChat;
import com.chatapp.chat_application.domain.model.user.User;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.domain.service.ConversationDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateGroupUseCaseTest {
    
    @Mock
    private GroupChatRepositoryPort groupChatRepository;
    
    @Mock
    private ConversationRepositoryPort conversationRepository;
    
    @Mock
    private UserRepositoryPort userRepository;
    
    @Mock
    private MessageQueuePort messageQueue;
    
    @Mock
    private ConversationDomainService conversationDomainService;
    
    private CreateGroupUseCase createGroupUseCase;
    
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        createGroupUseCase = new CreateGroupUseCase(
            groupChatRepository,
            conversationRepository,
            userRepository,
            messageQueue,
            conversationDomainService
        );
    }
    
    @Test
    void testExecute_Success() {
        CreateGroupRequest request = CreateGroupRequest.builder()
                .creatorId("user1")
                .name("Test Group")
                .description("Test Description")
                .memberIds(new String[]{"user1", "user2", "user3"})
                .build();
        
        User user1 = User.builder().id("user1").username("user1").status(UserStatus.ONLINE).build();
        User user2 = User.builder().id("user2").username("user2").status(UserStatus.ONLINE).build();
        User user3 = User.builder().id("user3").username("user3").status(UserStatus.ONLINE).build();
        
        List<User> users = Arrays.asList(user1, user2, user3);
        
        Conversation savedConversation = Conversation.builder()
                .id("conv123")
                .type(ConversationType.GROUP)
                .groupName("Test Group")
                .createdBy("user1")
                .participants(new ArrayList<>(Arrays.asList("user1", "user2", "user3")))
                .createdAt(LocalDateTime.now())
                .build();
        
        GroupChat savedGroupChat = GroupChat.builder()
                .id("group123")
                .conversationId("conv123")
                .name("Test Group")
                .description("Test Description")
                .createdBy("user1")
                .adminIds(new ArrayList<>(Arrays.asList("user1")))
                .memberIds(new ArrayList<>(Arrays.asList("user1", "user2", "user3")))
                .createdAt(LocalDateTime.now())
                .build();
        
        when(userRepository.findByIds(any())).thenReturn(users);
        when(conversationRepository.save(any(Conversation.class))).thenReturn(savedConversation);
        when(groupChatRepository.save(any(GroupChat.class))).thenReturn(savedGroupChat);
        
        GroupChatResponse response = createGroupUseCase.execute(request);
        
        assertNotNull(response);
        assertEquals("group123", response.getId());
        assertEquals("Test Group", response.getName());
        assertEquals("user1", response.getCreatedBy());
        assertTrue(response.getAdminIds().contains("user1"));
        assertEquals(3, response.getMembers().size());
        
        verify(userRepository).findByIds(any());
        verify(conversationRepository).save(any(Conversation.class));
        verify(groupChatRepository).save(any(GroupChat.class));
    }
    
    @Test
    void testExecute_InvalidGroupName() {
        CreateGroupRequest request = CreateGroupRequest.builder()
                .creatorId("user1")
                .name("")
                .memberIds(new String[]{"user1", "user2"})
                .build();
        
        Exception exception = assertThrows(RuntimeException.class, () -> createGroupUseCase.execute(request));
        assertNotNull(exception);
        
        verify(conversationRepository, never()).save(any());
    }
    
    @Test
    void testExecute_InsufficientMembers() {
        CreateGroupRequest request = CreateGroupRequest.builder()
                .creatorId("user1")
                .name("Test Group")
                .memberIds(new String[]{"user1"})
                .build();
        
        Exception exception = assertThrows(RuntimeException.class, () -> createGroupUseCase.execute(request));
        assertNotNull(exception);
        
        verify(conversationRepository, never()).save(any());
    }
}