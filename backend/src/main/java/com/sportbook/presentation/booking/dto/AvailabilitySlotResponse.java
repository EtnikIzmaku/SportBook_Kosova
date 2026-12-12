package com.sportbook.presentation.booking.dto;

import com.sportbook.business.booking.model.TimeSlot;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AvailabilitySlotResponse(LocalDateTime startDateTime, LocalDateTime endDateTime) {

    public static AvailabilitySlotResponse from(LocalDate date, TimeSlot slot) {
        return new AvailabilitySlotResponse(
                date.atTime(slot.getStartTime()),
                date.atTime(slot.getEndTime()));
    }
}
