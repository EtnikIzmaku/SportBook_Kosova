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
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class BookingServiceImpl implements BookingService {

    private static final int BOOKING_LOCK_STRIPES = 64;

    private final BookingRepository bookingRepository;
    private final BookingValidationService bookingValidationService;
    private final BookingMapper bookingMapper;
    private final CourtService courtService;
    private final ReentrantLock[] bookingCreationLocks;

    @Autowired
    public BookingServiceImpl(
            BookingRepository bookingRepository,
            BookingValidationService bookingValidationService,
            BookingMapper bookingMapper,
            CourtService courtService) {
        this.bookingRepository = bookingRepository;
        this.bookingValidationService = bookingValidationService;
        this.bookingMapper = bookingMapper;
        this.courtService = courtService;
        this.bookingCreationLocks = new ReentrantLock[BOOKING_LOCK_STRIPES];
        Arrays.setAll(this.bookingCreationLocks, ignored -> new ReentrantLock(true));
    }

    BookingServiceImpl(
            BookingRepository bookingRepository,
            AvailabilityService availabilityService,
            BookingMapper bookingMapper,
            CourtService courtService) {
        this(bookingRepository, new BookingValidationService(availabilityService), bookingMapper, courtService);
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
    public List<Booking> getBookingsForOwner(User owner) {
        if (owner == null || owner.userID() <= 0 || !owner.hasRole(User.OWNER)) {
            throw new SecurityException("Only a facility owner can view facility bookings");
        }
        return bookingRepository.findBookingsForOwner(owner.userID()).stream()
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

        ReentrantLock lock = bookingCreationLocks[Math.floorMod(courtID, BOOKING_LOCK_STRIPES)];
        lock.lock();
        boolean unlockAfterTransaction = false;
        try {
            unlockAfterTransaction = releaseLockAfterTransaction(lock);
            bookingValidationService.validateCreateRequest(courtID, start, end);

            Booking booking = Booking.create(userID, courtID, start, end);
            BookingEntity saved = bookingRepository.save(bookingMapper.toEntity(booking));
            return bookingMapper.toModel(saved);
        } finally {
            if (!unlockAfterTransaction) {
                lock.unlock();
            }
        }
    }

    private boolean releaseLockAfterTransaction(ReentrantLock lock) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return false;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                lock.unlock();
            }
        });
        return true;
    }

    @Override
    @Transactional
    public Booking confirmBooking(int bookingID) {
        if (bookingID <= 0) {
            throw new IllegalArgumentException("bookingID must be positive");
        }
        BookingEntity entity = findBookingForUpdate(bookingID);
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
        BookingEntity entity = findBookingForUpdate(bookingID);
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
    public int expirePendingBookings(LocalDateTime expiredBefore) {
        if (expiredBefore == null) {
            throw new IllegalArgumentException("An expiration cutoff is required");
        }
        List<BookingEntity> expired = bookingRepository.findExpiredPendingBookingsForUpdate(expiredBefore);
        for (BookingEntity entity : expired) {
            Booking booking = bookingMapper.toModel(entity);
            booking.cancel("Payment expired");
            bookingRepository.save(bookingMapper.toEntity(booking));
        }
        return expired.size();
    }

    @Override
    @Transactional
    public int completeEndedBookings(LocalDateTime endedBefore) {
        if (endedBefore == null) {
            throw new IllegalArgumentException("A completion cutoff is required");
        }
        List<BookingEntity> ended = bookingRepository.findEndedConfirmedBookingsForUpdate(endedBefore);
        for (BookingEntity entity : ended) {
            Booking booking = bookingMapper.toModel(entity);
            booking.complete(endedBefore);
            bookingRepository.save(bookingMapper.toEntity(booking));
        }
        return ended.size();
    }

    @Override
    @Transactional
    public Booking completeBooking(int bookingID, LocalDateTime completedAt) {
        if (bookingID <= 0 || completedAt == null) {
            throw new IllegalArgumentException("A valid booking ID and completion time are required");
        }
        BookingEntity entity = findBookingForUpdate(bookingID);
        Booking booking = bookingMapper.toModel(entity);
        booking.complete(completedAt);
        BookingEntity saved = bookingRepository.save(bookingMapper.toEntity(booking));
        return bookingMapper.toModel(saved);
    }

    private BookingEntity findBookingForUpdate(int bookingID) {
        return bookingRepository.findByIdForUpdate(bookingID)
                .orElseThrow(() -> new BookingNotFoundException(bookingID));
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

        BookingEntity entity = findBookingForUpdate(bookingID);
        Booking booking = bookingMapper.toModel(entity);
        if (booking.getUserID() != userID) {
            throw new SecurityException("Only the owner can cancel this booking");
        }

        booking.cancel(reason);
        return bookingMapper.toModel(bookingRepository.save(bookingMapper.toEntity(booking)));
    }
}
