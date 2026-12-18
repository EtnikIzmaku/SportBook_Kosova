package com.sportbook.service;

import com.sportbook.domain.TimeSlot;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface AvailabilityService {

    List<TimeSlot> getAvailableSlots(int courtID, LocalDate date);

    boolean isAvailable(int courtID, LocalDateTime start, LocalDateTime end);
}
