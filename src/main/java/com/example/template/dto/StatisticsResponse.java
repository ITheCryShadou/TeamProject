package com.example.template.dto;

public record StatisticsResponse(
    long totalUsers,
    long totalItems,
    long totalComments,
    Double averageRating
) {
}
