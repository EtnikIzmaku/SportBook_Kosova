package com.sportbook.presentation.review.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateReviewReportRequest(
        @NotBlank @Size(max = 200) String reason,
        @Size(max = 2000) String details) {
}
