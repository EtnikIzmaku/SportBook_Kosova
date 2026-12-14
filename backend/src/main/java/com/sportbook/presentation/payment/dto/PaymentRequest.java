package com.sportbook.presentation.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(
        @Positive int bookingID,
        @NotBlank String method,
        boolean simulateFailure) {
}
