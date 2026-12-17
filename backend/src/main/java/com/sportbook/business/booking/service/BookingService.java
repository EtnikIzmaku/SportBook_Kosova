package com.sportbook.business.booking.service;

import com.sportbook.business.booking.model.Booking;
import com.sportbook.common.security.User;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingService {

    Booking createBooking(int userID, int courtID, LocalDateTime start, LocalDateTime end);

    Booking confirmBooking(int bookingID);

    Booking cancelPendingBooking(int bookingID, String reason);

    int expirePendingBookings(LocalDateTime expiredBefore);

    int completeEndedBookings(LocalDateTime endedBefore);

    Booking completeBooking(int bookingID, LocalDateTime completedAt);

    Booking cancelBooking(int userID, int bookingID);

    Booking cancelBooking(int userID, int bookingID, String reason);

    List<Booking> getBookingsForUser(int userID);

    List<Booking> getBookingsForOwner(User owner);

    Booking getBooking(User requester, int bookingID);

    boolean isBookingCompleted(int bookingID);
}
