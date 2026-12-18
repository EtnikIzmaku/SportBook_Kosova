package com.sportbook.service;

public class RequestedCourtNotFoundException extends RuntimeException {

    public RequestedCourtNotFoundException(int courtID) {
        super("Court not found: " + courtID);
    }
}
