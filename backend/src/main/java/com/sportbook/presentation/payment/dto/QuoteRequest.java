package com.sportbook.presentation.payment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record QuoteRequest(
        @Positive int courtID,
        @NotNull LocalDateTime start,
        @NotNull LocalDateTime end) {
}
