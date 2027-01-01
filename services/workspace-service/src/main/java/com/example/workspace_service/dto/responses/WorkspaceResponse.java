package com.example.workspace_service.dto.responses;

import java.time.Instant;
import java.util.UUID;

public record WorkspaceResponse(
        UUID id,
        String name,
        String description,
        String logoUrl,
        UUID createdBy,
        String status,
        Instant createdAt,
        Instant updatedAt
) {}