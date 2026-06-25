package com.example.template.dto;

import java.time.Instant;

public record CommentResponse(
    Long id,
    String content,
    Long itemId,
    UserResponse author,
    Instant createdAt,
    Instant updatedAt
) {
}
