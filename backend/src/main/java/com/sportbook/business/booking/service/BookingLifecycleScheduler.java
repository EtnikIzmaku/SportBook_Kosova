package com.sportbook.business.booking.service;

import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookingLifecycleScheduler {

    private final BookingService bookingService;
    private final long pendingTimeoutMillis;

    public BookingLifecycleScheduler(
            BookingService bookingService,
            @Value("${app.booking.pending-timeout-ms:900000}") long pendingTimeoutMillis) {
        if (pendingTimeoutMillis <= 0) {
            throw new IllegalArgumentException("Booking pending timeout must be positive");
        }
        this.bookingService = bookingService;
        this.pendingTimeoutMillis = pendingTimeoutMillis;
    }

    @Scheduled(fixedDelayString = "${app.booking.lifecycle-check-delay-ms:60000}")
    public void updateEndedAndExpiredBookings() {
        LocalDateTime now = LocalDateTime.now();
        bookingService.completeEndedBookings(now);
        bookingService.expirePendingBookings(now.minus(Duration.ofMillis(pendingTimeoutMillis)));
    }
}
