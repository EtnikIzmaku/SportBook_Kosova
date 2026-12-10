package com.sportbook.business.booking.service;

import com.sportbook.business.booking.model.Booking;
import com.sportbook.data.booking.entity.BookingEntity;
import com.sportbook.data.booking.mapper.BookingMapper;
import com.sportbook.data.booking.repository.BookingRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final AvailabilityService availabilityService;
    private final BookingMapper bookingMapper;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            AvailabilityService availabilityService,
            BookingMapper bookingMapper) {
        this.bookingRepository = bookingRepository;
        this.availabilityService = availabilityService;
        this.bookingMapper = bookingMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getBookingsForUser(int userID) {
        if (userID <= 0) {
            throw new IllegalArgumentException("userID must be positive");
        }
        return bookingRepository.findBookingsForUser(userID).stream()
                .map(bookingMapper::toModel)
                .toList();
    }
    @Override
    @Transactional
    public Booking createBooking(int userID, int courtID,
                                LocalDateTime start, LocalDateTime end) {
        if (userID <= 0) {
            throw new IllegalArgumentException("userID must be positive");
        }
        if (!availabilityService.isAvailable(courtID, start, end)) {
            throw new IllegalStateException("The court is not available for the requested time");
        }

        Booking booking = Booking.create(userID, courtID, start, end);
        BookingEntity saved = bookingRepository.save(bookingMapper.toEntity(booking));
        return bookingMapper.toModel(saved);
    }

    @Override
    @Transactional
    public Booking cancelBooking(int userID, int bookingID) {
        if (userID <= 0 || bookingID <= 0) {
            throw new IllegalArgumentException("userID and bookingID must be positive");
        }

        BookingEntity entity = bookingRepository.findById(bookingID)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingID));
        Booking booking = bookingMapper.toModel(entity);
        if (booking.getUserID() != userID) {
            throw new SecurityException("Only the owner can cancel this booking");
        }

        booking.cancel(null);
        return bookingMapper.toModel(bookingRepository.save(bookingMapper.toEntity(booking)));
    }
}
