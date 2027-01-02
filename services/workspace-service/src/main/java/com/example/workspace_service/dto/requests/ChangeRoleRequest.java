package com.example.workspace_service.dto.requests;

import com.example.workspace_service.enums.WorkspaceRole;

import java.util.UUID;

public record ChangeRoleRequest(
        UUID workspaceId,
        UUID memberUserId,
        WorkspaceRole newRole
) {
}
