package com.example.workspace_service.dto.responses;

import com.example.workspace_service.enums.InvitationStatus;
import com.example.workspace_service.enums.WorkspaceRole;

import java.time.Instant;
import java.util.UUID;

public record InvitationResponse(
        UUID id,
        UUID workspaceId,
        UUID invitedBy,
        String email,
        WorkspaceRole role,
        InvitationStatus status,
        Instant expiresAt,
        UUID acceptedBy,
        Instant acceptedAt,
        Instant revokedAt,
        Instant createdAt
) {}
