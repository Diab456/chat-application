package com.chatapp.chat_application.integration;

import com.chatapp.chat_application.application.dto.request.group.CreateGroupRequest;
import com.chatapp.chat_application.application.dto.response.group.GroupChatResponse;
import com.chatapp.chat_application.application.usecase.group.CreateGroupUseCase;
import com.chatapp.chat_application.domain.model.user.UserStatus;
import com.chatapp.chat_application.infrastructure.persistence.document.UserDocument;
import com.chatapp.chat_application.infrastructure.persistence.repository.ConversationMongoRepository;
import com.chatapp.chat_application.infrastructure.persistence.repository.GroupChatMongoRepository;
import com.chatapp.chat_application.infrastructure.persistence.repository.UserMongoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class GroupChatIntegrationTest {

    @Autowired
    private CreateGroupUseCase createGroupUseCase;

    @Autowired
    private UserMongoRepository userRepository;

    @Autowired
    private ConversationMongoRepository conversationRepository;

    @Autowired
    private GroupChatMongoRepository groupChatRepository;

    private UserDocument savedCreator;
    private UserDocument savedMember1;
    private UserDocument savedMember2;

    @BeforeEach
    public void setUp() {
        userRepository.deleteAll();
        conversationRepository.deleteAll();
        groupChatRepository.deleteAll();

        UserDocument creator = new UserDocument();
        creator.setUsername("creator");
        creator.setEmail("creator@test.com");
        creator.setPassword("password");
        creator.setStatus(UserStatus.ONLINE.name());
        creator.setCreatedAt(LocalDateTime.now());

        UserDocument member1 = new UserDocument();
        member1.setUsername("member1");
        member1.setEmail("member1@test.com");
        member1.setPassword("password");
        member1.setStatus(UserStatus.ONLINE.name());
        member1.setCreatedAt(LocalDateTime.now());

        UserDocument member2 = new UserDocument();
        member2.setUsername("member2");
        member2.setEmail("member2@test.com");
        member2.setPassword("password");
        member2.setStatus(UserStatus.ONLINE.name());
        member2.setCreatedAt(LocalDateTime.now());

        savedCreator = userRepository.save(creator);
        savedMember1 = userRepository.save(member1);
        savedMember2 = userRepository.save(member2);
    }

    @AfterEach
    public void tearDown() {
        groupChatRepository.deleteAll();
        conversationRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void testCreateGroupChat() {
        CreateGroupRequest request = CreateGroupRequest.builder()
                .creatorId(savedCreator.getId())
                .name("Test Group")
                .description("Integration Test Group")
                .memberIds(new String[]{savedCreator.getId(), savedMember1.getId(), savedMember2.getId()})
                .allowMemberAddOthers(true)
                .allowMemberEditInfo(false)
                .build();

        GroupChatResponse response = createGroupUseCase.execute(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("Test Group", response.getName());
        assertEquals("Integration Test Group", response.getDescription());
        assertEquals(savedCreator.getId(), response.getCreatedBy());
        assertEquals(3, response.getMemberCount());
        assertTrue(response.getAdminIds().contains(savedCreator.getId()));
    }
}