package com.sportbook.business.booking.service;

import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

/** Validates booking input and checks its availability before it is persisted. */
@Service
public class BookingValidationService {

    private final AvailabilityService availabilityService;

    public BookingValidationService(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    public void validateCreateRequest(int courtID, LocalDateTime start, LocalDateTime end) {
        if (courtID <= 0 || start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("A valid court and booking interval are required");
        }
        if (!start.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("A booking must start in the future");
        }
        if (!availabilityService.isAvailable(courtID, start, end)) {
            throw new IllegalStateException("The court is not available for the requested time");
        }
    }
}
