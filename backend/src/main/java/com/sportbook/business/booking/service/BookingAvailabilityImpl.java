package com.sportbook.business.booking.service;

import com.sportbook.data.booking.repository.BookingRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingAvailabilityImpl implements BookingAvailability {

    private final BookingRepository bookingRepository;

    public BookingAvailabilityImpl(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasActiveBookings(int courtID, LocalDateTime from, LocalDateTime to) {
        if (courtID <= 0 || from == null || to == null || !to.isAfter(from)) {
            throw new IllegalArgumentException("A valid court and time period are required");
        }
        return !bookingRepository.findActiveOverlappingBookings(courtID, from, to).isEmpty();
    }
}
