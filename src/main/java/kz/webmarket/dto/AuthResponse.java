package kz.webmarket.dto;

public record AuthResponse(
        String token,
        String username,
        String role
) {}
