package com.example.template.dto;

import com.example.template.enums.ItemStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
    @NotBlank
    @Size(max = 80)
    String name,

    @Size(max = 500)
    String description,

    ItemStatus status
) {
}
