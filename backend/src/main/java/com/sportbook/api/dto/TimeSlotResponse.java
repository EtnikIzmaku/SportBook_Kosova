package com.sportbook.api.dto;

import com.sportbook.domain.TimeSlot;
import java.time.LocalDate;
import java.time.LocalTime;

public record TimeSlotResponse(LocalTime startTime, LocalTime endTime) {

    public static TimeSlotResponse from(TimeSlot slot) {
        return new TimeSlotResponse(slot.getStartTime(), slot.getEndTime());
    }
}
