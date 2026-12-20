package com.sportbook.service;

import com.sportbook.domain.Booking;
import com.sportbook.domain.BookingStatus;
import com.sportbook.domain.Payment;
import com.sportbook.domain.PaymentStatus;
import com.sportbook.repository.PaymentRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefundCancellationService {
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final BookingService bookingService;

    public RefundCancellationService(PaymentRepository paymentRepository, PaymentService paymentService,
                                     BookingService bookingService) {
        this.paymentRepository = paymentRepository;
        this.paymentService = paymentService;
        this.bookingService = bookingService;
    }

    @Transactional
    public Payment refund(int paymentID, int userID, BigDecimal amount) {
        var entity = paymentRepository.findByIdForUpdate(paymentID)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentID));
        Booking booking = bookingService.getBookingsForUser(userID).stream()
                .filter(item -> item.getBookingID() == entity.getBookingID())
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (booking.getStatus() == BookingStatus.COMPLETED)
            throw new IllegalStateException("Completed bookings cannot be cancelled");

        Payment payment = paymentService.refundPayment(paymentID, userID, amount);
        if (payment.getStatus() == PaymentStatus.REFUNDED && booking.getStatus() != BookingStatus.CANCELLED) {
            bookingService.cancelBooking(userID, booking.getBookingID(), "Payment refunded");
        }
        return payment;
    }
}
