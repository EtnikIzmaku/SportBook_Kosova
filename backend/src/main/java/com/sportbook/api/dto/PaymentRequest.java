package com.sportbook.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(
        @Positive int bookingID,
        @NotBlank String method,
        boolean simulateFailure) {
}
