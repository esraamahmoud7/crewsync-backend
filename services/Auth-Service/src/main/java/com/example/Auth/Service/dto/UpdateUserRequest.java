package com.example.Auth.Service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank
        @Size(max = 100)
        String fullName,

        @Size(max = 500)
        String avatarUrl
)
{}
