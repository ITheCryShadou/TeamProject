package com.example.template.dto;

import java.time.Instant;

public record RatingResponse(
    Long id,
    Long itemId,
    UserResponse user,
    Integer value,
    Instant createdAt,
    Instant updatedAt
) {
}
