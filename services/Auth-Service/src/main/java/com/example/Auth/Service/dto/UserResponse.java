package com.example.Auth.Service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;


public record UserResponse(
//        UUID id,
        String fullName,
        String email,
        String avatarUrl,
        boolean active,
        boolean emailVerified,
        LocalDateTime createdAt
) {}
