package com.sportbook.presentation.booking.controller;

import com.sportbook.business.booking.service.AvailabilityService;
import com.sportbook.presentation.booking.dto.AvailabilitySlotResponse;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courts/{courtID}/availability")
@Validated
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @GetMapping
    public List<AvailabilitySlotResponse> getAvailableSlots(
            @PathVariable int courtID,
            @RequestParam @NotNull LocalDate date) {
        return availabilityService.getAvailableSlots(courtID, date).stream()
                .map(slot -> AvailabilitySlotResponse.from(date, slot))
                .toList();
    }

    @GetMapping("/check")
    public boolean isSlotAvailable(
            @PathVariable int courtID,
            @RequestParam @NotNull LocalDateTime startDateTime,
            @RequestParam @NotNull LocalDateTime endDateTime) {
        return availabilityService.isAvailable(courtID, startDateTime, endDateTime);
    }
}
