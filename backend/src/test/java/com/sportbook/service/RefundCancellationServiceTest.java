package com.sportbook.service;

import com.sportbook.domain.Booking;
import com.sportbook.domain.BookingStatus;
import com.sportbook.domain.Payment;
import com.sportbook.domain.PaymentStatus;
import com.sportbook.repository.PaymentEntity;
import com.sportbook.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class RefundCancellationServiceTest {
    private final PaymentRepository repository = mock(PaymentRepository.class);
    private final PaymentService payments = mock(PaymentService.class);
    private final BookingService bookings = mock(BookingService.class);
    private final RefundCancellationService service = new RefundCancellationService(repository, payments, bookings);
    private final BigDecimal amount = new BigDecimal("20.00");

    @BeforeEach
    void setUp() {
        PaymentEntity entity = new PaymentEntity();
        entity.setBookingID(2);
        when(repository.findByIdForUpdate(1)).thenReturn(Optional.of(entity));
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        Booking booking = Booking.restore(2, 3, 4, start, start.plusHours(1),
                BookingStatus.CONFIRMED, LocalDateTime.now(), null);
        when(bookings.getBookingsForUser(3)).thenReturn(List.of(booking));
    }

    @Test
    void cancelsAfterFullRefund() {
        Payment payment = new Payment();
        payment.setStatus(PaymentStatus.REFUNDED);
        when(payments.refundPayment(1, 3, amount)).thenReturn(payment);
        assertSame(payment, service.refund(1, 3, amount));
        verify(bookings).cancelBooking(3, 2, "Payment refunded");
    }

    @Test
    void keepsBookingAfterPartialRefund() {
        Payment payment = new Payment();
        payment.setStatus(PaymentStatus.PARTIALLY_REFUNDED);
        when(payments.refundPayment(1, 3, amount)).thenReturn(payment);
        assertSame(payment, service.refund(1, 3, amount));
        verify(bookings, never()).cancelBooking(anyInt(), anyInt(), anyString());
    }

    @Test
    void keepsBookingWhenRefundFails() {
        when(payments.refundPayment(1, 3, amount)).thenThrow(new IllegalStateException());
        assertThrows(IllegalStateException.class, () -> service.refund(1, 3, amount));
        verify(bookings, never()).cancelBooking(anyInt(), anyInt(), anyString());
    }
}
