package com.example.template.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ItemCreateRequest(
    @NotBlank
    @Size(max = 120)
    String title,

    @NotBlank
    @Size(max = 2000)
    String description,

    @NotNull
    Long categoryId
) {
}
