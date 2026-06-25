package com.example.template.dto;

import java.time.Instant;

public record FavoriteResponse(
    Long id,
    ItemResponse item,
    Instant createdAt
) {
}
