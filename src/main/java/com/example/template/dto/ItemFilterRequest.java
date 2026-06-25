package com.example.template.dto;

import com.example.template.enums.ItemStatus;
import java.time.Instant;

public record ItemFilterRequest(
    Long categoryId,
    Long userId,
    ItemStatus status,
    String keyword,
    Integer minRating,
    Instant createdAfter,
    Instant createdBefore
) {
}
