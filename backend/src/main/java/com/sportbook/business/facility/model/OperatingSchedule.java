package com.sportbook.business.facility.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public class OperatingSchedule {

    private final int scheduleID;
    private final DayOfWeek dayOfWeek;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final ScheduleType scheduleType;
    private final LocalDate validFrom;
    private final LocalDate validTo;
    private final String closureReason;
    private final Court court;

    public OperatingSchedule(Court court, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime,
                             ScheduleType scheduleType, LocalDate validFrom, LocalDate validTo,
                             String closureReason) {
        this(0, dayOfWeek, startTime, endTime, scheduleType, validFrom, validTo, closureReason, court);
    }

    public OperatingSchedule(int scheduleID, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime,
                             ScheduleType scheduleType, LocalDate validFrom, LocalDate validTo,
                             String closureReason, Court court) {
        if (startTime != null && endTime != null && !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
        if (validFrom != null && validTo != null && validFrom.isAfter(validTo)) {
            throw new IllegalArgumentException("Valid from must not be after valid to");
        }
        if (scheduleType == ScheduleType.CLOSURE && (closureReason == null || closureReason.isBlank())) {
            throw new IllegalArgumentException("A closure requires a reason");
        }
        if (scheduleType == ScheduleType.CLOSURE && (startTime != null || endTime != null)) {
            throw new IllegalArgumentException("A closure covers whole days and must not have start or end time");
        }
        this.scheduleID = scheduleID;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.scheduleType = scheduleType;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.closureReason = closureReason;
        this.court = court;
    }

    public boolean appliesTo(LocalDate date) {
        boolean inPeriod = (validFrom == null || !date.isBefore(validFrom))
                && (validTo == null || !date.isAfter(validTo));
        return inPeriod && (scheduleType == ScheduleType.CLOSURE || date.getDayOfWeek() == dayOfWeek);
    }

    public boolean overlaps(OperatingSchedule other) {
        if (scheduleType != other.scheduleType || !periodOverlaps(other)) {
            return false;
        }
        if (scheduleType == ScheduleType.CLOSURE) {
            return true;
        }
        return dayOfWeek == other.dayOfWeek
                && startTime.isBefore(other.endTime)
                && other.startTime.isBefore(endTime);
    }

    private boolean periodOverlaps(OperatingSchedule other) {
        boolean startsBeforeOtherEnds = validFrom == null || other.validTo == null || !validFrom.isAfter(other.validTo);
        boolean endsAfterOtherStarts = validTo == null || other.validFrom == null || !validTo.isBefore(other.validFrom);
        return startsBeforeOtherEnds && endsAfterOtherStarts;
    }

    public int getScheduleID() {
        return scheduleID;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public ScheduleType getScheduleType() {
        return scheduleType;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public String getClosureReason() {
        return closureReason;
    }

    public Court getCourt() {
        return court;
    }
}
