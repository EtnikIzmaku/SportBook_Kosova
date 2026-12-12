package com.sportbook.business.booking.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Booking {

    private final int bookingID;
    private final int userID;
    private final int courtID;
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private BookingStatus status;
    private final LocalDateTime createdAt;
    private String cancellationReason;

    private Booking(
            int bookingID,
            int userID,
            int courtID,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            BookingStatus status,
            LocalDateTime createdAt,
            String cancellationReason) {
        if (userID <= 0) {
            throw new IllegalArgumentException("userID must be positive");
        }
        if (courtID <= 0) {
            throw new IllegalArgumentException("courtID must be positive");
        }
        if (startDateTime == null || endDateTime == null || !endDateTime.isAfter(startDateTime)) {
            throw new IllegalArgumentException("Booking end must be after booking start");
        }

        this.bookingID = bookingID;
        this.userID = userID;
        this.courtID = courtID;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.cancellationReason = cancellationReason;
    }

    public static Booking create(int userID, int courtID, LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (startDateTime == null || !startDateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("A booking must start in the future");
        }
        return new Booking(
                0,
                userID,
                courtID,
                startDateTime,
                endDateTime,
                BookingStatus.PENDING,
                LocalDateTime.now(),
                null);
    }

    public static Booking restore(
            int bookingID,
            int userID,
            int courtID,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            BookingStatus status,
            LocalDateTime createdAt,
            String cancellationReason) {
        if (bookingID <= 0) {
            throw new IllegalArgumentException("bookingID must be positive");
        }
        return new Booking(
                bookingID,
                userID,
                courtID,
                startDateTime,
                endDateTime,
                status,
                createdAt,
                cancellationReason);
    }

    public void confirm() {
        if (status != BookingStatus.PENDING) {
            throw new IllegalStateException("Only a pending booking can be confirmed");
        }
        status = BookingStatus.CONFIRMED;
    }

    public void complete(LocalDateTime completedAt) {
        Objects.requireNonNull(completedAt, "completedAt must not be null");
        if (status != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Only a confirmed booking can be completed");
        }
        if (completedAt.isBefore(endDateTime)) {
            throw new IllegalStateException("A booking cannot be completed before its end time");
        }
        status = BookingStatus.COMPLETED;
    }
    public void cancel(String reason) {
        if (status == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled");
        }
        if (status == BookingStatus.COMPLETED) {
            throw new IllegalStateException("Completed booking cannot be cancelled");
        }
        status = BookingStatus.CANCELLED;
        cancellationReason = reason;
    }

    public boolean overlaps(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Requested end must be after requested start");
        }
        return startDateTime.isBefore(end) && endDateTime.isAfter(start);
    }

    public int getBookingID() {
        return bookingID;
    }

    public int getUserID() {
        return userID;
    }

    public int getCourtID() {
        return courtID;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }
}
