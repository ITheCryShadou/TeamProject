package com.example.template.dto;

import com.example.template.enums.ItemStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(
    @NotNull
    ItemStatus status
) {
}
