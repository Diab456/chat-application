package com.chatapp.chat_application.api.rest.group;

import com.chatapp.chat_application.application.dto.request.group.CreateGroupRequest;
import com.chatapp.chat_application.application.dto.request.group.UpdateGroupRequest;
import com.chatapp.chat_application.application.dto.response.common.ApiResponse;
import com.chatapp.chat_application.application.dto.response.group.GroupChatResponse;
import com.chatapp.chat_application.application.port.out.UserRepositoryPort;
import com.chatapp.chat_application.application.usecase.group.AddMemberUseCase;
import com.chatapp.chat_application.application.usecase.group.CreateGroupUseCase;
import com.chatapp.chat_application.application.usecase.group.LeaveGroupUseCase;
import com.chatapp.chat_application.application.usecase.group.RemoveMemberUseCase;
import com.chatapp.chat_application.application.usecase.group.UpdateGroupUseCase;
import com.chatapp.chat_application.domain.model.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/groups")
@RequiredArgsConstructor
public class GroupChatController {
    
    private final CreateGroupUseCase createGroupUseCase;
    private final UpdateGroupUseCase updateGroupUseCase;
    private final AddMemberUseCase addMemberUseCase;
    private final RemoveMemberUseCase removeMemberUseCase;
    private final LeaveGroupUseCase leaveGroupUseCase;
    private final UserRepositoryPort userRepository;
    
    @PostMapping
    public ResponseEntity<ApiResponse<GroupChatResponse>> createGroup(@RequestBody CreateGroupRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        request.setCreatorId(currentUserId);
        
        GroupChatResponse response = createGroupUseCase.execute(request);
        
        return ResponseEntity.ok(ApiResponse.success("Group created successfully", response));
    }
    
    @PutMapping("/{groupId}")
    public ResponseEntity<ApiResponse<GroupChatResponse>> updateGroup(
            @PathVariable String groupId,
            @RequestBody UpdateGroupRequest request) {
        
        request.setGroupId(groupId);
        
        GroupChatResponse response = updateGroupUseCase.execute(request);
        
        return ResponseEntity.ok(ApiResponse.success("Group updated successfully", response));
    }
    
    @PostMapping("/{groupId}/members")
    public ResponseEntity<ApiResponse<GroupChatResponse>> addMember(
            @PathVariable String groupId,
            @RequestParam String memberId) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        GroupChatResponse response = addMemberUseCase.execute(groupId, currentUserId, memberId);
        
        return ResponseEntity.ok(ApiResponse.success("Member added successfully", response));
    }
    
    @DeleteMapping("/{groupId}/members/{memberId}")
    public ResponseEntity<ApiResponse<GroupChatResponse>> removeMember(
            @PathVariable String groupId,
            @PathVariable String memberId) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        GroupChatResponse response = removeMemberUseCase.execute(groupId, currentUserId, memberId);
        
        return ResponseEntity.ok(ApiResponse.success("Member removed successfully", response));
    }
    
    @PostMapping("/{groupId}/leave")
    public ResponseEntity<ApiResponse<String>> leaveGroup(@PathVariable String groupId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        leaveGroupUseCase.execute(groupId, currentUserId);
        
        return ResponseEntity.ok(ApiResponse.success("Left group successfully", "Success"));
    }
    
    @PostMapping("/{groupId}/members/{memberId}/promote")
    public ResponseEntity<ApiResponse<GroupChatResponse>> promoteToAdmin(
            @PathVariable String groupId,
            @PathVariable String memberId) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        GroupChatResponse response = removeMemberUseCase.promoteToAdmin(groupId, currentUserId, memberId);
        
        return ResponseEntity.ok(ApiResponse.success("Member promoted to admin", response));
    }
    
    @PostMapping("/{groupId}/members/{memberId}/demote")
    public ResponseEntity<ApiResponse<GroupChatResponse>> demoteFromAdmin(
            @PathVariable String groupId,
            @PathVariable String memberId) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = getCurrentUserId(authentication);
        
        GroupChatResponse response = removeMemberUseCase.demoteFromAdmin(groupId, currentUserId, memberId);
        
        return ResponseEntity.ok(ApiResponse.success("Admin demoted to member", response));
    }
    
    private String getCurrentUserId(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}