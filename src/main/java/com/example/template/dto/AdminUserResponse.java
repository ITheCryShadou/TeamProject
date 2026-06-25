package com.example.template.dto;

import java.time.Instant;
import java.util.Set;

public record AdminUserResponse(
    Long id,
    String username,
    String email,
    boolean blocked,
    Set<String> roles,
    Instant createdAt,
    Instant updatedAt
) {
}
