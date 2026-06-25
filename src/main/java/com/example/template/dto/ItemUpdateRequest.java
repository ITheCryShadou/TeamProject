package com.example.template.dto;

import jakarta.validation.constraints.Size;

public record ItemUpdateRequest(
    @Size(max = 120)
    String title,

    @Size(max = 2000)
    String description,

    Long categoryId
) {
}
