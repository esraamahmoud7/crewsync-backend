package com.example.workspace_service.dto.requests;

import java.util.UUID;

public record RemoveMemberRequest(
        UUID workspaceId,
        UUID memberUserId
) {
}
