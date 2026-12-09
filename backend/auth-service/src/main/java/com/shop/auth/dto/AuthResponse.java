package com.shop.auth.dto;

public record AuthResponse(String accessToken, String refreshToken, String tokenType, long expiresIn, UserSummary user) {
    public record UserSummary(Long id, String email, String fullName, String role) { }
}
