package com.example.template.dto;

import com.example.template.enums.ItemStatus;
import java.time.Instant;

public record ItemResponse(
    Long id,
    String title,
    String description,
    ItemStatus status,
    CategoryResponse category,
    UserResponse owner,
    Double averageRating,
    int commentsCount,
    Instant createdAt,
    Instant updatedAt
) {
}
