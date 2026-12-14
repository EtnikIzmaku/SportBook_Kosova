package com.sportbook.business.booking.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sportbook.business.booking.model.Booking;
import com.sportbook.business.booking.model.BookingStatus;
import com.sportbook.business.facility.model.Court;
import com.sportbook.business.facility.model.Facility;
import com.sportbook.business.facility.service.CourtService;
import com.sportbook.common.security.User;
import com.sportbook.data.booking.entity.BookingEntity;
import com.sportbook.data.booking.mapper.BookingMapper;
import com.sportbook.data.booking.repository.BookingRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookingServiceImplTest {

    private BookingRepository bookingRepository;
    private BookingMapper bookingMapper;
    private CourtService courtService;
    private BookingServiceImpl bookingService;
    private BookingEntity bookingEntity;
    private Booking booking;

    @BeforeEach
    void setUp() {
        bookingRepository = mock(BookingRepository.class);
        bookingMapper = mock(BookingMapper.class);
        courtService = mock(CourtService.class);
        bookingService = new BookingServiceImpl(
                bookingRepository, mock(AvailabilityService.class), bookingMapper, courtService);

        bookingEntity = mock(BookingEntity.class);
        booking = mock(Booking.class);
        when(bookingRepository.findById(12)).thenReturn(Optional.of(bookingEntity));
        when(bookingRepository.findByIdForUpdate(12)).thenReturn(Optional.of(bookingEntity));
        when(bookingMapper.toModel(bookingEntity)).thenReturn(booking);
    }

    @Test
    void bookingCustomerCanViewTheirBookingWithoutCourtLookup() {
        when(bookingEntity.getUserID()).thenReturn(7);

        Booking result = bookingService.getBooking(new User(7, Set.of(User.PLAYER)), 12);

        assertSame(booking, result);
        verifyNoInteractions(courtService);
    }

    @Test
    void facilityOwnerCanViewBookingForTheirCourt() {
        when(bookingEntity.getUserID()).thenReturn(7);
        when(bookingEntity.getCourtID()).thenReturn(21);
        Court court = mock(Court.class);
        Facility facility = mock(Facility.class);
        when(courtService.getCourtDetails(21)).thenReturn(Optional.of(court));
        when(court.getFacility()).thenReturn(facility);
        when(facility.isOwnedBy(42)).thenReturn(true);

        Booking result = bookingService.getBooking(new User(42, Set.of(User.OWNER)), 12);

        assertSame(booking, result);
    }

    @Test
    void otherUserCannotViewBooking() {
        when(bookingEntity.getUserID()).thenReturn(7);

        assertThrows(SecurityException.class,
                () -> bookingService.getBooking(new User(42, Set.of(User.PLAYER)), 12));
    }

    @Test
    void confirmsPendingBookingAfterSuccessfulPaymentCallback() {
        Booking pending = Booking.restore(12, 7, 21,
                LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(1),
                BookingStatus.PENDING, LocalDateTime.now(), null);
        Booking confirmed = Booking.restore(12, 7, 21,
                pending.getStartDateTime(), pending.getEndDateTime(),
                BookingStatus.CONFIRMED, pending.getCreatedAt(), null);
        when(bookingMapper.toModel(bookingEntity)).thenReturn(pending, confirmed);
        when(bookingMapper.toEntity(any(Booking.class))).thenReturn(bookingEntity);
        when(bookingRepository.save(bookingEntity)).thenReturn(bookingEntity);

        Booking result = bookingService.confirmBooking(12);

        assertEquals(BookingStatus.CONFIRMED, result.getStatus());
        ArgumentCaptor<Booking> savedBooking = ArgumentCaptor.forClass(Booking.class);
        verify(bookingMapper).toEntity(savedBooking.capture());
        assertEquals(BookingStatus.CONFIRMED, savedBooking.getValue().getStatus());
    }

    @Test
    void cannotConfirmBookingMoreThanOnce() {
        Booking confirmed = Booking.restore(12, 7, 21,
                LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(1),
                BookingStatus.CONFIRMED, LocalDateTime.now(), null);
        when(bookingMapper.toModel(bookingEntity)).thenReturn(confirmed);

        assertThrows(IllegalStateException.class, () -> bookingService.confirmBooking(12));
    }

    @Test
    void cancelsPendingBookingAfterPaymentFailureOrTimeout() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        Booking pending = Booking.restore(12, 7, 21, start, start.plusHours(1),
                BookingStatus.PENDING, LocalDateTime.now(), null);
        Booking cancelled = Booking.restore(12, 7, 21, start, start.plusHours(1),
                BookingStatus.CANCELLED, pending.getCreatedAt(), "Payment expired");
        when(bookingMapper.toModel(bookingEntity)).thenReturn(pending, cancelled);
        when(bookingMapper.toEntity(any(Booking.class))).thenReturn(bookingEntity);
        when(bookingRepository.save(bookingEntity)).thenReturn(bookingEntity);

        Booking result = bookingService.cancelPendingBooking(12, " Payment expired ");

        assertEquals(BookingStatus.CANCELLED, result.getStatus());
        assertEquals("Payment expired", result.getCancellationReason());
        ArgumentCaptor<Booking> savedBooking = ArgumentCaptor.forClass(Booking.class);
        verify(bookingMapper).toEntity(savedBooking.capture());
        assertEquals(BookingStatus.CANCELLED, savedBooking.getValue().getStatus());
        assertEquals("Payment expired", savedBooking.getValue().getCancellationReason());
    }

    @Test
    void cannotCancelConfirmedBookingAsPendingPayment() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        Booking confirmed = Booking.restore(12, 7, 21, start, start.plusHours(1),
                BookingStatus.CONFIRMED, LocalDateTime.now(), null);
        when(bookingMapper.toModel(bookingEntity)).thenReturn(confirmed);

        assertThrows(IllegalStateException.class,
                () -> bookingService.cancelPendingBooking(12, "Payment failed"));
    }

    @Test
    void expirationCancelsOnlyPendingBookingsWithPaymentExpiredReason() {
        LocalDateTime createdAt = LocalDateTime.now().minusMinutes(20);
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(15);
        Booking pending = Booking.restore(12, 7, 21, start, start.plusHours(1),
                BookingStatus.PENDING, createdAt, null);
        when(bookingRepository.findExpiredPendingBookingsForUpdate(cutoff)).thenReturn(List.of(bookingEntity));
        when(bookingMapper.toModel(bookingEntity)).thenReturn(pending);
        when(bookingMapper.toEntity(any(Booking.class))).thenReturn(bookingEntity);
        when(bookingRepository.save(bookingEntity)).thenReturn(bookingEntity);

        int expiredCount = bookingService.expirePendingBookings(cutoff);

        assertEquals(1, expiredCount);
        ArgumentCaptor<Booking> savedBooking = ArgumentCaptor.forClass(Booking.class);
        verify(bookingMapper).toEntity(savedBooking.capture());
        assertEquals(BookingStatus.CANCELLED, savedBooking.getValue().getStatus());
        assertEquals("Payment expired", savedBooking.getValue().getCancellationReason());
    }

    @Test
    void completionJobMarksEndedConfirmedBookingsCompleted() {
        LocalDateTime start = LocalDateTime.now().minusHours(2);
        LocalDateTime endedBefore = LocalDateTime.now();
        Booking confirmed = Booking.restore(12, 7, 21, start, start.plusHours(1),
                BookingStatus.CONFIRMED, start.minusDays(1), null);
        when(bookingRepository.findEndedConfirmedBookingsForUpdate(endedBefore)).thenReturn(List.of(bookingEntity));
        when(bookingMapper.toModel(bookingEntity)).thenReturn(confirmed);
        when(bookingMapper.toEntity(any(Booking.class))).thenReturn(bookingEntity);
        when(bookingRepository.save(bookingEntity)).thenReturn(bookingEntity);

        int completedCount = bookingService.completeEndedBookings(endedBefore);

        assertEquals(1, completedCount);
        ArgumentCaptor<Booking> savedBooking = ArgumentCaptor.forClass(Booking.class);
        verify(bookingMapper).toEntity(savedBooking.capture());
        assertEquals(BookingStatus.COMPLETED, savedBooking.getValue().getStatus());
    }

    @Test
    void completesConfirmedBookingOnlyAfterItsEndTime() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        Booking confirmed = Booking.restore(12, 7, 21, start, start.plusHours(1),
                BookingStatus.CONFIRMED, LocalDateTime.now(), null);
        Booking completed = Booking.restore(12, 7, 21, start, start.plusHours(1),
                BookingStatus.COMPLETED, confirmed.getCreatedAt(), null);
        when(bookingMapper.toModel(bookingEntity)).thenReturn(confirmed, completed);
        when(bookingMapper.toEntity(any(Booking.class))).thenReturn(bookingEntity);
        when(bookingRepository.save(bookingEntity)).thenReturn(bookingEntity);

        Booking result = bookingService.completeBooking(12, confirmed.getEndDateTime());

        assertEquals(BookingStatus.COMPLETED, result.getStatus());
        ArgumentCaptor<Booking> savedBooking = ArgumentCaptor.forClass(Booking.class);
        verify(bookingMapper).toEntity(savedBooking.capture());
        assertEquals(BookingStatus.COMPLETED, savedBooking.getValue().getStatus());
    }

    @Test
    void rejectsCompletionBeforeBookingEnd() {
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        Booking confirmed = Booking.restore(12, 7, 21, start, start.plusHours(1),
                BookingStatus.CONFIRMED, LocalDateTime.now(), null);
        when(bookingMapper.toModel(bookingEntity)).thenReturn(confirmed);

        assertThrows(IllegalStateException.class,
                () -> bookingService.completeBooking(12, confirmed.getEndDateTime().minusNanos(1)));
    }

    @Test
    void concurrentRequestsCannotCreateTwoBookingsForTheSameCourtSlot() throws Exception {
        AtomicBoolean occupied = new AtomicBoolean(false);
        AvailabilityService availabilityService = mock(AvailabilityService.class);
        BookingEntity savedEntity = mock(BookingEntity.class);
        when(availabilityService.isAvailable(anyInt(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenAnswer(invocation -> !occupied.get());
        when(bookingMapper.toEntity(any(Booking.class))).thenReturn(savedEntity);
        when(bookingRepository.save(savedEntity)).thenAnswer(invocation -> {
            Thread.sleep(100);
            occupied.set(true);
            return savedEntity;
        });
        when(bookingMapper.toModel(savedEntity)).thenReturn(mock(Booking.class));
        bookingService = new BookingServiceImpl(
                bookingRepository, availabilityService, bookingMapper, courtService);

        LocalDateTime start = LocalDateTime.now().plusDays(3);
        LocalDateTime end = start.plusHours(1);
        CountDownLatch startTogether = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> first = executor.submit(() -> tryCreate(startTogether, start, end));
            Future<Boolean> second = executor.submit(() -> tryCreate(startTogether, start, end));
            startTogether.countDown();

            int successfulBookings = (first.get(5, TimeUnit.SECONDS) ? 1 : 0)
                    + (second.get(5, TimeUnit.SECONDS) ? 1 : 0);

            assertEquals(1, successfulBookings);
            verify(bookingRepository).save(savedEntity);
        } finally {
            executor.shutdownNow();
        }
    }

    private boolean tryCreate(CountDownLatch startTogether, LocalDateTime start, LocalDateTime end)
            throws InterruptedException {
        startTogether.await();
        try {
            bookingService.createBooking(7, 21, start, end);
            return true;
        } catch (IllegalStateException unavailable) {
            return false;
        }
    }
}
