package com.sportbook.presentation.facility.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleRequest(
        String dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        @NotBlank String scheduleType,
        LocalDate validFrom,
        LocalDate validTo,
        String closureReason) {
}
