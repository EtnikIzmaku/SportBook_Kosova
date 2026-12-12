package com.sportbook.business.booking.service;

import java.time.LocalDateTime;

public interface BookingAvailability {

    boolean hasActiveBookings(int courtID, LocalDateTime from, LocalDateTime to);
}
