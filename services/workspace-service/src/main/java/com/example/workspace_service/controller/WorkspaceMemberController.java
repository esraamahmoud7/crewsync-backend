package com.example.workspace_service.controller;


import com.example.workspace_service.dto.requests.ChangeRoleRequest;
import com.example.workspace_service.dto.requests.RemoveMemberRequest;
import com.example.workspace_service.dto.responses.WorkspaceMemberResponse;
import com.example.workspace_service.service.WorkspaceMemberService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/workspaceMembers")
@AllArgsConstructor
public class WorkspaceMemberController {

    @Autowired
    final WorkspaceMemberService workspaceMemberService;

    @GetMapping("/getWorkspaceMembers/{workspaceId}")
    public ResponseEntity<List<WorkspaceMemberResponse>> getWorkspaceMembers(@PathVariable UUID workspaceId) {
        List<WorkspaceMemberResponse> members = workspaceMemberService.getWorkspaceMembers(workspaceId);
        return ResponseEntity.ok(members);
    }

    @PostMapping("/updateMemberRole")
    public ResponseEntity<WorkspaceMemberResponse> updateMemberRole(
            @RequestBody ChangeRoleRequest request,
            @AuthenticationPrincipal UUID currentUserId
    ) {
        WorkspaceMemberResponse updatedMember =
                workspaceMemberService.updateMemberRole(request, currentUserId);

        return ResponseEntity.ok(updatedMember);
    }

    @DeleteMapping("/removeMember")
    public ResponseEntity<Void> removeMember(
            @RequestBody RemoveMemberRequest request,
            @AuthenticationPrincipal UUID currentUserId
    ) {
        workspaceMemberService.removeMember(
                request,
                currentUserId
        );

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/leaveWorkspace/{workspaceId}")
    public ResponseEntity<Void> leaveWorkspace(
            @PathVariable UUID workspaceId,
            @AuthenticationPrincipal UUID currentUserId
    ) {
        workspaceMemberService.leaveWorkspace(workspaceId, currentUserId);

        return ResponseEntity.noContent().build();
    }
}
