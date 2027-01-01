package com.example.workspace_service.dto.requests;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record TransferOwnershipRequest(

        @NotNull
        UUID newOwnerId
) {}
