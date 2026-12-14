package com.sportbook.business.booking.service;

import com.sportbook.business.booking.model.Booking;
import com.sportbook.business.booking.model.BookingStatus;
import com.sportbook.business.facility.model.Court;
import com.sportbook.business.facility.service.CourtService;
import com.sportbook.common.security.User;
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
    private final CourtService courtService;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            AvailabilityService availabilityService,
            BookingMapper bookingMapper,
            CourtService courtService) {
        this.bookingRepository = bookingRepository;
        this.availabilityService = availabilityService;
        this.bookingMapper = bookingMapper;
        this.courtService = courtService;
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
    @Transactional(readOnly = true)
    public Booking getBooking(User requester, int bookingID) {
        if (requester == null || requester.userID() <= 0 || bookingID <= 0) {
            throw new IllegalArgumentException("A valid requester and booking ID are required");
        }
        BookingEntity entity = bookingRepository.findById(bookingID)
                .orElseThrow(() -> new BookingNotFoundException(bookingID));
        boolean isBookingCustomer = entity.getUserID() == requester.userID();
        boolean isFacilityOwner = !isBookingCustomer
                && requester.hasRole(User.OWNER)
                && courtService.getCourtDetails(entity.getCourtID())
                        .map(Court::getFacility)
                        .map(facility -> facility.isOwnedBy(requester.userID()))
                        .orElse(false);
        if (!isBookingCustomer && !isFacilityOwner) {
            throw new SecurityException("Only the booking customer or facility owner can view this booking");
        }
        return bookingMapper.toModel(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isBookingCompleted(int bookingID) {
        if (bookingID <= 0) {
            throw new IllegalArgumentException("bookingID must be positive");
        }
        BookingEntity booking = bookingRepository.findById(bookingID)
                .orElseThrow(() -> new BookingNotFoundException(bookingID));
        return "COMPLETED".equals(booking.getStatus());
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
    public Booking confirmBooking(int bookingID) {
        if (bookingID <= 0) {
            throw new IllegalArgumentException("bookingID must be positive");
        }
        BookingEntity entity = bookingRepository.findById(bookingID)
                .orElseThrow(() -> new BookingNotFoundException(bookingID));
        Booking booking = bookingMapper.toModel(entity);
        booking.confirm();
        BookingEntity saved = bookingRepository.save(bookingMapper.toEntity(booking));
        return bookingMapper.toModel(saved);
    }

    @Override
    @Transactional
    public Booking cancelPendingBooking(int bookingID, String reason) {
        if (bookingID <= 0 || reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A valid booking ID and cancellation reason are required");
        }
        BookingEntity entity = bookingRepository.findById(bookingID)
                .orElseThrow(() -> new BookingNotFoundException(bookingID));
        Booking booking = bookingMapper.toModel(entity);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("Only a pending booking can be cancelled for payment failure or timeout");
        }
        booking.cancel(reason.trim());
        BookingEntity saved = bookingRepository.save(bookingMapper.toEntity(booking));
        return bookingMapper.toModel(saved);
    }

    @Override
    @Transactional
    public Booking completeBooking(int bookingID, LocalDateTime completedAt) {
        if (bookingID <= 0 || completedAt == null) {
            throw new IllegalArgumentException("A valid booking ID and completion time are required");
        }
        BookingEntity entity = bookingRepository.findById(bookingID)
                .orElseThrow(() -> new BookingNotFoundException(bookingID));
        Booking booking = bookingMapper.toModel(entity);
        booking.complete(completedAt);
        BookingEntity saved = bookingRepository.save(bookingMapper.toEntity(booking));
        return bookingMapper.toModel(saved);
    }

    @Override
    @Transactional
    public Booking cancelBooking(int userID, int bookingID) {
        return cancelBooking(userID, bookingID, null);
    }

    @Override
    @Transactional
    public Booking cancelBooking(int userID, int bookingID, String reason) {
        if (userID <= 0 || bookingID <= 0) {
            throw new IllegalArgumentException("userID and bookingID must be positive");
        }

        BookingEntity entity = bookingRepository.findById(bookingID)
                .orElseThrow(() -> new BookingNotFoundException(bookingID));
        Booking booking = bookingMapper.toModel(entity);
        if (booking.getUserID() != userID) {
            throw new SecurityException("Only the owner can cancel this booking");
        }

        booking.cancel(reason);
        return bookingMapper.toModel(bookingRepository.save(bookingMapper.toEntity(booking)));
    }
}
