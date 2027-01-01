package com.example.workspace_service.dto.responses;

import java.util.UUID;

public record MemberProfileResponse(
        UUID userId,
        String fullName,
        String email,
        String avatarUrl
) {}
