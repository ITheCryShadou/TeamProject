package com.example.template.dto;

import com.example.template.enums.ItemStatus;

public record CategoryResponse(
    Long id,
    String name,
    String description,
    ItemStatus status
) {
}
