package com.abig.Cartify.dto.auth;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String name,
        String email,
        String role
) {
}
