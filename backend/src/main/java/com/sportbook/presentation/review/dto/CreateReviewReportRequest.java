package com.sportbook.presentation.review.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateReviewReportRequest(
        @Positive int reviewID,
        @NotBlank @Size(max = 200) String reason,
        @Size(max = 2000) String details) {
}
