package com.sportbook.presentation.review.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OwnerReplyRequest(@NotBlank @Size(max = 2000) String response) {
}
