package com.sportbook.presentation.booking.dto;

import java.time.LocalDate;
import java.util.List;

public record AvailabilityResponse(int courtID, LocalDate date, List<TimeSlotResponse> availableSlots) {
}
