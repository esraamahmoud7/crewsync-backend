package com.example.workspace_service.dto.requests;

import com.example.workspace_service.enums.WorkspaceRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InviteMemberRequest(

        @NotBlank
        @Email
        String email,

        @NotNull
        WorkspaceRole role
) {}