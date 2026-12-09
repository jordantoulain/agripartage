package fr.agripartage.api.features.auth.dto;

public record AuthResponse(
        String token,
        String email,
        String role
) {
}
