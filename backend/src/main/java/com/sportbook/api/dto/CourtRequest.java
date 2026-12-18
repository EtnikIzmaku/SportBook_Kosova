package com.sportbook.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CourtRequest(
        int sportID,
        @NotBlank String name,
        @Positive int capacity,
        String surfaceType,
        boolean isIndoor) {
}
