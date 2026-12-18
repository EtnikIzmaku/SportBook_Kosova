package com.sportbook.presentation.payment.controller;

import com.sportbook.business.booking.model.Booking;
import com.sportbook.business.booking.model.BookingStatus;
import com.sportbook.business.booking.service.BookingService;
import com.sportbook.business.payment.model.Payment;
import com.sportbook.business.payment.model.Quote;
import com.sportbook.business.payment.service.PaymentService;
import com.sportbook.business.payment.service.QuoteService;
import com.sportbook.common.security.CurrentUser;
import com.sportbook.presentation.payment.dto.PaymentRequest;
import com.sportbook.presentation.payment.dto.PaymentResponse;
import com.sportbook.presentation.payment.dto.RefundRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final BookingService bookingService;
    private final QuoteService quoteService;
    private final CurrentUser currentUser;
    private final long pendingTimeoutMillis;

    public PaymentController(PaymentService paymentService, BookingService bookingService,
                             QuoteService quoteService, CurrentUser currentUser,
                             @Value("${app.booking.pending-timeout-ms:900000}") long pendingTimeoutMillis) {
        if (pendingTimeoutMillis <= 0) {
            throw new IllegalArgumentException("Booking pending timeout must be positive");
        }
        this.paymentService = paymentService;
        this.bookingService = bookingService;
        this.quoteService = quoteService;
        this.currentUser = currentUser;
        this.pendingTimeoutMillis = pendingTimeoutMillis;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse simulate(@Valid @RequestBody PaymentRequest request) {
        int userID = currentUser.getCurrentUser().userID();
        Booking booking = bookingService.getBookingsForUser(userID).stream()
                .filter(candidate -> candidate.getBookingID() == request.bookingID())
                .findFirst().orElseThrow(() -> new SecurityException("Booking not found for current user"));
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Payment can only be simulated for a pending booking");
        }
        LocalDateTime paymentDeadline = booking.getCreatedAt().plus(Duration.ofMillis(pendingTimeoutMillis));
        if (!LocalDateTime.now().isBefore(paymentDeadline)) {
            try {
                bookingService.cancelPendingBooking(booking.getBookingID(), "Payment expired");
            } catch (IllegalStateException ignored) {
                // The lifecycle scheduler may have cancelled the booking concurrently.
            }
            throw new ResponseStatusException(HttpStatus.GONE, "The 15-minute payment window has expired");
        }
        Quote quote = quoteService.calculateQuote(booking.getCourtID(),
                booking.getStartDateTime(), booking.getEndDateTime());
        Payment payment = paymentService.simulatePayment(booking.getBookingID(),
                quote.getPriceRule().getPRuleID(), quote.getAmount(), quote.getCurrency(),
                request.method(), request.simulateFailure());
        return PaymentResponse.from(payment);
    }

    @GetMapping("/me")
    public List<PaymentResponse> getMyPayments() {
        return paymentService.getPaymentsForUser(currentUser.getCurrentUser().userID()).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    @PostMapping("/{paymentID}/refunds")
    public PaymentResponse refund(@PathVariable int paymentID, @Valid @RequestBody RefundRequest request) {
        return PaymentResponse.from(paymentService.refundPayment(
                paymentID, currentUser.getCurrentUser().userID(), request.amount()));
    }
}
