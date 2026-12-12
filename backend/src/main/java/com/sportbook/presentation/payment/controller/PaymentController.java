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
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final BookingService bookingService;
    private final QuoteService quoteService;
    private final CurrentUser currentUser;

    public PaymentController(PaymentService paymentService, BookingService bookingService,
                             QuoteService quoteService, CurrentUser currentUser) {
        this.paymentService = paymentService;
        this.bookingService = bookingService;
        this.quoteService = quoteService;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse simulate(@Valid @RequestBody PaymentRequest request) {
        int userID = currentUser.getCurrentUser().userID();
        Booking booking = bookingService.getBookingsForUser(userID).stream()
                .filter(candidate -> candidate.getBookingID() == request.bookingID())
                .findFirst().orElseThrow(() -> new SecurityException("Booking not found for current user"));
        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.COMPLETED) {
            throw new IllegalStateException("Payment cannot be simulated for a cancelled or completed booking");
        }
        Quote quote = quoteService.calculateQuote(booking.getCourtID(),
                booking.getStartDateTime(), booking.getEndDateTime());
        Payment payment = paymentService.simulatePayment(booking.getBookingID(),
                quote.getPriceRule().getPRuleID(), quote.getAmount(), quote.getCurrency(), request.method());
        return PaymentResponse.from(payment);
    }

    @PostMapping("/{paymentID}/refunds")
    public PaymentResponse refund(@PathVariable int paymentID, @Valid @RequestBody RefundRequest request) {
        return PaymentResponse.from(paymentService.refundPayment(
                paymentID, currentUser.getCurrentUser().userID(), request.amount()));
    }
}
