package com.example.Auth.Service.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {}
