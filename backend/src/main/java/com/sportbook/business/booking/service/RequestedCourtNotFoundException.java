package com.sportbook.business.booking.service;

public class RequestedCourtNotFoundException extends RuntimeException {

    public RequestedCourtNotFoundException(int courtID) {
        super("Court not found: " + courtID);
    }
}
