package kz.webmarket.dto;

public record LoginRequest(
        String username,
        String password
) {}
