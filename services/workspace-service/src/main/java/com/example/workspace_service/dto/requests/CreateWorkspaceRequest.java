package com.example.workspace_service.dto.requests;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWorkspaceRequest(

        @NotBlank(message = "Workspace name is required")
        @Size(max = 255)
        String name,

        String description,

        @Size(max = 500)
        String logoUrl
) {}
