package com.example.template.dto;

public record AuthResponse(
    String token,
    UserResponse user
) {
}
