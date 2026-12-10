package com.sportbook.business.booking.service;

import com.sportbook.business.booking.model.TimeSlot;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface AvailabilityService {

    List<TimeSlot> getAvailableSlots(int courtID, LocalDate date);

    boolean isAvailable(int courtID, LocalDateTime start, LocalDateTime end);
}
