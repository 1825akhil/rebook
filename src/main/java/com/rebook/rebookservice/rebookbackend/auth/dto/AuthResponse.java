package com.rebook.rebookservice.rebookbackend.auth.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        AuthUserDto user) {
}
