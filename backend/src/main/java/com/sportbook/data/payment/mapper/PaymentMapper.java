package com.sportbook.data.payment.mapper;

import com.sportbook.business.payment.model.Payment;
import com.sportbook.business.payment.model.PaymentStatus;
import com.sportbook.data.payment.entity.PaymentEntity;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public Payment toDomain(PaymentEntity entity) {
        Payment payment = new Payment();
        payment.setPaymentID(entity.getPaymentID());
        payment.setBookingID(entity.getBookingID());
        payment.setPRuleID(entity.getPRuleID());
        payment.setAmount(entity.getAmount());
        payment.setCurrency(entity.getCurrency());
        payment.setMethod(entity.getMethod());
        payment.setStatus(PaymentStatus.valueOf(entity.getStatus()));
        payment.setCreatedAt(entity.getCreatedAt());
        payment.setProcessedAt(entity.getProcessedAt());
        payment.setRefundAmount(entity.getRefundAmount());
        payment.setTransactionReference(entity.getTransactionReference());
        return payment;
    }

    public PaymentEntity toEntity(Payment payment) {
        PaymentEntity entity = new PaymentEntity();
        entity.setPaymentID(payment.getPaymentID());
        entity.setBookingID(payment.getBookingID());
        entity.setPRuleID(payment.getPRuleID());
        entity.setAmount(payment.getAmount());
        entity.setCurrency(payment.getCurrency());
        entity.setMethod(payment.getMethod());
        entity.setStatus(payment.getStatus().name());
        entity.setCreatedAt(payment.getCreatedAt());
        entity.setProcessedAt(payment.getProcessedAt());
        entity.setRefundAmount(payment.getRefundAmount());
        entity.setTransactionReference(payment.getTransactionReference());
        return entity;
    }
}
