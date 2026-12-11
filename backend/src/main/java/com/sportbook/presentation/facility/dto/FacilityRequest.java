package com.sportbook.presentation.facility.dto;

import jakarta.validation.constraints.NotBlank;

public record FacilityRequest(
        @NotBlank String name,
        String description,
        @NotBlank String address,
        @NotBlank String city,
        double latitude,
        double longitude) {
}
