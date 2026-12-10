package com.sportbook.business.booking.service;

import com.sportbook.business.booking.model.Booking;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingService {

    Booking createBooking(int userID, int courtID, LocalDateTime start, LocalDateTime end);

    Booking cancelBooking(int userID, int bookingID);

    List<Booking> getBookingsForUser(int userID);
}
