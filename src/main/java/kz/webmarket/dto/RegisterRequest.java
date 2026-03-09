package kz.webmarket.dto;

import kz.webmarket.model.Role;

public record RegisterRequest(
        String username,
        String password,
        String firstName,
        String lastName,
        String email,
        Role role
) {}
