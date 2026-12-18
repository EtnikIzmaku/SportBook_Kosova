package com.sportbook.service;

import com.sportbook.domain.OperatingSchedule;
import com.sportbook.domain.ScheduleType;
import com.sportbook.common.security.User;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ScheduleService {

    OperatingSchedule defineSchedule(User owner, int courtID, DayOfWeek dayOfWeek, LocalTime startTime,
                                     LocalTime endTime, ScheduleType scheduleType, LocalDate validFrom,
                                     LocalDate validTo, String closureReason);

    List<OperatingSchedule> getOperatingHours(int courtID, LocalDate date);

    void removeSchedule(User owner, int courtID, int scheduleID);
}
