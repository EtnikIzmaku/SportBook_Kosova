package com.sportbook.presentation.booking.dto;

import com.sportbook.business.booking.model.Booking;
import java.time.LocalDateTime;

public record BookingResponse(
        int bookingID,
        int courtID,
        int userID,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        String status,
        LocalDateTime createdAt) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getBookingID(),
                booking.getCourtID(),
                booking.getUserID(),
                booking.getStartDateTime(),
                booking.getEndDateTime(),
                booking.getStatus().name(),
                booking.getCreatedAt());
    }
}
