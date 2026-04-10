package io.aireservas.core.identity.api.dto;

public record AuthResponse(
    String accessToken,
    String tokenType,
    long expiresIn,
    UserSummaryResponse user
) {
}
