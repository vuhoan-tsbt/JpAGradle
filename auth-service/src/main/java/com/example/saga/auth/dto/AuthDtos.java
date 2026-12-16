package com.example.saga.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 50) String username,
            @NotBlank @Size(min = 6, max = 100) String password
    ) {
    }

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password
    ) {
    }

    public record RefreshTokenRequest(
            @NotBlank String refreshToken
    ) {
    }

    public record AuthResponse(
            Long userId,
            String username,
            List<String> roles,
            String accessToken,
            String refreshToken,
            String tokenType
    ) {
    }

    public record UserProfileResponse(
            Long userId,
            String username,
            List<String> roles
    ) {
    }
}
