package com.sportbook.business.booking.service;

public class BookingNotFoundException extends RuntimeException {

    public BookingNotFoundException(int bookingID) {
        super("Booking not found: " + bookingID);
    }
}
