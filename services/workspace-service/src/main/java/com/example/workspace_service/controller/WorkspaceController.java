package com.example.workspace_service.controller;

import com.example.workspace_service.dto.requests.CreateWorkspaceRequest;
import com.example.workspace_service.dto.requests.UpdateWorkspaceRequest;
import com.example.workspace_service.dto.responses.WorkspaceResponse;
import com.example.workspace_service.service.WorkspaceService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/workspaces")
@AllArgsConstructor
public class WorkspaceController {

    @Autowired
    private final WorkspaceService workspaceService;

    //create workspace
    @PostMapping("/create")
    public ResponseEntity<WorkspaceResponse> createWorkspace(
            @Valid @RequestBody CreateWorkspaceRequest request,
            @AuthenticationPrincipal UUID userId
    ) {
        WorkspaceResponse response = workspaceService.createWorkspace(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // retrieve workspace by id
    @GetMapping("/{workspaceId}")
    public ResponseEntity<WorkspaceResponse> getWorkspaceById(
            @PathVariable UUID workspaceId,
            @AuthenticationPrincipal UUID userId
    ) {
        WorkspaceResponse response = workspaceService.getWorkspaceById(workspaceId, userId);
        return ResponseEntity.ok(response);
    }

    // 3. Get current user's workspaces
    @GetMapping("/my-workspaces")
    public ResponseEntity<List<WorkspaceResponse>> getMyWorkspaces(
            @AuthenticationPrincipal UUID userId
    ) {
        List<WorkspaceResponse> response =
                workspaceService.getMyWorkspaces(userId);

        return ResponseEntity.ok(response);
    }

    // 4. Update workspace
    @PatchMapping("/{workspaceId}")
    public ResponseEntity<WorkspaceResponse> updateWorkspace(
            @PathVariable UUID workspaceId,
            @Valid @RequestBody UpdateWorkspaceRequest request,
            @AuthenticationPrincipal UUID userId
    ) {
        WorkspaceResponse response =
                workspaceService.updateWorkspace(
                        workspaceId,
                        request,
                        userId
                );

        return ResponseEntity.ok(response);
    }
}
