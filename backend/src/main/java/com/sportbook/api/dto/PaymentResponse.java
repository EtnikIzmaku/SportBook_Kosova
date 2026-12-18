package com.sportbook.api.dto;

import com.sportbook.domain.Payment;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        int paymentID,
        int bookingID,
        int pRuleID,
        BigDecimal amount,
        String currency,
        String method,
        String status,
        LocalDateTime createdAt,
        LocalDateTime processedAt,
        BigDecimal refundAmount,
        String transactionReference) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(payment.getPaymentID(), payment.getBookingID(), payment.getPRuleID(),
                payment.getAmount(), payment.getCurrency(), payment.getMethod(), payment.getStatus().name(),
                payment.getCreatedAt(), payment.getProcessedAt(), payment.getRefundAmount(),
                payment.getTransactionReference());
    }
}
