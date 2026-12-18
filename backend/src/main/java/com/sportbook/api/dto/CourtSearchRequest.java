package com.sportbook.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CourtSearchRequest(
        int sportID,
        @NotBlank String city,
        double latitude,
        double longitude) {
}
