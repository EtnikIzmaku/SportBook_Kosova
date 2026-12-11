package com.sportbook.presentation.facility.dto;

import com.sportbook.business.facility.model.OperatingSchedule;
import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleResponse(
        int scheduleID,
        int courtID,
        String dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        String scheduleType,
        LocalDate validFrom,
        LocalDate validTo,
        String closureReason) {

    public static ScheduleResponse from(OperatingSchedule s) {
        return new ScheduleResponse(s.getScheduleID(), s.getCourt().getCourtID(),
                s.getDayOfWeek() == null ? null : s.getDayOfWeek().name(), s.getStartTime(), s.getEndTime(),
                s.getScheduleType().name(), s.getValidFrom(), s.getValidTo(), s.getClosureReason());
    }
}
