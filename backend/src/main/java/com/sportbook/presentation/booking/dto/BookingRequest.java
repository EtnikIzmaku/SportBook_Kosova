package com.sportbook.presentation.booking.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record BookingRequest(
        @Positive int courtID,
        @NotNull LocalDateTime startDateTime,
        @NotNull LocalDateTime endDateTime) {
}
