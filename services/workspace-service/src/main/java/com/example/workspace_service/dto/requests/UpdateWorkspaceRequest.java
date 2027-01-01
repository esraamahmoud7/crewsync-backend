package com.example.workspace_service.dto.requests;

import jakarta.validation.constraints.Size;

public record UpdateWorkspaceRequest(

        @Size(max = 255)
        String name,

        String description,

        @Size(max = 500)
        String logoUrl
) {}