package com.sportbook.business.booking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class BookingTest {

    @Test
    void createStartsInPendingState() {
        Booking booking = Booking.create(4, 8, futureStart(), futureStart().plusHours(1));

        assertEquals(BookingStatus.PENDING, booking.getStatus());
    }

    @Test
    void createRejectsBookingInThePast() {
        LocalDateTime start = LocalDateTime.now().minusHours(2);

        assertThrows(IllegalArgumentException.class,
                () -> Booking.create(4, 8, start, start.plusHours(1)));
    }

    @Test
    void confirmOnlyAllowsPendingBooking() {
        Booking booking = Booking.create(4, 8, futureStart(), futureStart().plusHours(1));

        booking.confirm();

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertThrows(IllegalStateException.class, booking::confirm);
    }

    @Test
    void completedBookingCannotBeCancelled() {
        LocalDateTime start = futureStart();
        Booking booking = Booking.create(4, 8, start, start.plusHours(1));
        booking.confirm();
        booking.complete(start.plusHours(1));

        assertEquals(BookingStatus.COMPLETED, booking.getStatus());
        assertThrows(IllegalStateException.class, () -> booking.cancel("reason"));
    }

    private LocalDateTime futureStart() {
        return LocalDateTime.now().plusDays(2).withSecond(0).withNano(0);
    }
}
