package com.sportbook.presentation.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

public record CreateReviewRequest(
        @Positive int bookingID,
        @Min(1) @Max(5) int rating,
        String comment) {
}
