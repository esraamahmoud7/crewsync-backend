package com.example.workspace_service.dto.requests;


import com.example.workspace_service.enums.WorkspaceRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(

        @NotNull
        WorkspaceRole role
) {}
