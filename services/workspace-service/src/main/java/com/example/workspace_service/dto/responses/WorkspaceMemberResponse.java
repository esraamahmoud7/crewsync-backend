package com.example.workspace_service.dto.responses;

import com.example.workspace_service.enums.MembershipStatus;
import com.example.workspace_service.enums.WorkspaceRole;

import java.time.Instant;
import java.util.UUID;

public record WorkspaceMemberResponse(
        UUID id,
        UUID workspaceId,
        UUID userId,
        String fullName,
        String email,
        String avatarUrl,
        WorkspaceRole role,
        MembershipStatus status,
        Instant joinedAt
) {}
