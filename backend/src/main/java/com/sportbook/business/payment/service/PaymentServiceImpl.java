package com.sportbook.business.payment.service;

import com.sportbook.business.payment.model.Payment;
import com.sportbook.business.payment.model.PaymentStatus;
import com.sportbook.business.booking.service.BookingService;
import com.sportbook.data.payment.entity.PaymentEntity;
import com.sportbook.data.payment.mapper.PaymentMapper;
import com.sportbook.data.payment.repository.PaymentRepository;
import com.sportbook.data.payment.repository.PriceRuleRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final PriceRuleRepository priceRuleRepository;
    private final BookingService bookingService;

    public PaymentServiceImpl(PaymentRepository paymentRepository, PaymentMapper paymentMapper,
                              PriceRuleRepository priceRuleRepository, BookingService bookingService) {
        this.paymentRepository = paymentRepository;
        this.paymentMapper = paymentMapper;
        this.priceRuleRepository = priceRuleRepository;
        this.bookingService = bookingService;
    }

    @Override
    @Transactional
    public Payment simulatePayment(int bookingID, int pRuleID, BigDecimal amount, String currency,
                                   String method, boolean simulateFailure) {
        if (bookingID <= 0 || pRuleID <= 0) throw new IllegalArgumentException("bookingID and pRuleID must be positive");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("amount must be positive");
        if (currency == null || !currency.matches("[A-Z]{3}")) throw new IllegalArgumentException("currency must be a 3-letter uppercase code");
        if (method == null || method.isBlank()) throw new IllegalArgumentException("Payment method is required");
        if (paymentRepository.existsByBookingIDAndStatus(bookingID, PaymentStatus.SUCCESS.name()))
            throw new IllegalStateException("This booking already has a successful payment");
        var priceRule = priceRuleRepository.findById(pRuleID)
                .orElseThrow(() -> new IllegalArgumentException("Price rule not found: " + pRuleID));
        if (!priceRule.getCurrency().equals(currency))
            throw new IllegalArgumentException("Payment currency must match the quoted price rule");
        Payment payment = new Payment();
        payment.setBookingID(bookingID);
        payment.setPRuleID(pRuleID);
        payment.setAmount(amount.setScale(2, java.math.RoundingMode.HALF_UP));
        payment.setCurrency(currency);
        payment.setMethod(method.trim());
        payment.setStatus(simulateFailure ? PaymentStatus.FAILED : PaymentStatus.SUCCESS);
        payment.setCreatedAt(LocalDateTime.now());
        payment.setProcessedAt(LocalDateTime.now());
        payment.setRefundAmount(BigDecimal.ZERO.setScale(2));
        payment.setTransactionReference("SIM-" + UUID.randomUUID());
        Payment savedPayment = paymentMapper.toDomain(
                paymentRepository.save(paymentMapper.toEntity(payment)));
        switch (savedPayment.getStatus()) {
            case SUCCESS -> bookingService.confirmBooking(bookingID);
            case FAILED -> bookingService.cancelPendingBooking(bookingID, "Payment failed");
            default -> throw new IllegalStateException(
                    "A simulated payment must finish with SUCCESS or FAILED");
        }
        return savedPayment;
    }

    @Override
    @Transactional
    public Payment refundPayment(int paymentID, int userID, BigDecimal amount) {
        if (paymentID <= 0 || userID <= 0) throw new IllegalArgumentException("paymentID and userID must be positive");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Refund amount must be positive");
        PaymentEntity entity = paymentRepository.findById(paymentID)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentID));
        Payment payment = paymentMapper.toDomain(entity);
        boolean ownsBooking = bookingService.getBookingsForUser(userID).stream()
                .anyMatch(booking -> booking.getBookingID() == payment.getBookingID());
        if (!ownsBooking) throw new SecurityException("Only the booking owner can request a refund");
        if (payment.getStatus() != PaymentStatus.SUCCESS && payment.getStatus() != PaymentStatus.PARTIALLY_REFUNDED)
            throw new IllegalStateException("Only successful, not fully refunded payments can be refunded");
        BigDecimal alreadyRefunded = payment.getRefundAmount() == null ? BigDecimal.ZERO : payment.getRefundAmount();
        BigDecimal totalRefund = alreadyRefunded.add(amount).setScale(2, java.math.RoundingMode.HALF_UP);
        if (totalRefund.compareTo(payment.getAmount()) > 0)
            throw new IllegalArgumentException("Cumulative refunds cannot exceed the payment amount");
        payment.setRefundAmount(totalRefund);
        payment.setStatus(totalRefund.compareTo(payment.getAmount()) == 0
                ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED);
        payment.setProcessedAt(LocalDateTime.now());
        return paymentMapper.toDomain(paymentRepository.save(paymentMapper.toEntity(payment)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsForUser(int userID) {
        if (userID <= 0) throw new IllegalArgumentException("userID must be positive");
        List<Integer> bookingIDs = bookingService.getBookingsForUser(userID).stream()
                .map(booking -> booking.getBookingID())
                .toList();
        if (bookingIDs.isEmpty()) return List.of();
        return paymentRepository.findByBookingIDInOrderByCreatedAtDesc(bookingIDs).stream()
                .map(paymentMapper::toDomain)
                .toList();
    }
}
