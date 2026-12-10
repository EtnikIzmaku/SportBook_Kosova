package com.sportbook.business.booking.service;

import com.sportbook.business.booking.model.Booking;
import java.time.LocalDateTime;

public interface BookingService {

    Booking createBooking(int userID, int courtID, LocalDateTime start, LocalDateTime end);

    Booking cancelBooking(int userID, int bookingID);
}
