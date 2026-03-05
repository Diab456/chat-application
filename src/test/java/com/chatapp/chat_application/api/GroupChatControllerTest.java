package com.chatapp.chat_application.api;

import com.chatapp.chat_application.api.rest.group.GroupChatController;
import com.chatapp.chat_application.application.dto.request.group.CreateGroupRequest;
import com.chatapp.chat_application.application.dto.response.group.GroupChatResponse;
import com.chatapp.chat_application.application.usecase.group.CreateGroupUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GroupChatControllerTest {
    
    @Mock
    private CreateGroupUseCase createGroupUseCase;
    
    @InjectMocks
    private GroupChatController groupChatController;
    
    @BeforeEach
    public void setUp() {
    }
    
    @Test
    void testCreateGroup() {
        CreateGroupRequest request = CreateGroupRequest.builder()
                .creatorId("user1")
                .name("Test Group")
                .description("Test Description")
                .memberIds(new String[]{"user1", "user2", "user3"})
                .build();
        
        GroupChatResponse response = GroupChatResponse.builder()
                .id("group123")
                .conversationId("conv123")
                .name("Test Group")
                .description("Test Description")
                .createdBy("user1")
                .members(new ArrayList<>())
                .memberCount(3)
                .adminIds(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();
        
        when(createGroupUseCase.execute(any(CreateGroupRequest.class))).thenReturn(response);
        
        ResponseEntity<?> result = groupChatController.createGroup(request);
        
        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }
}