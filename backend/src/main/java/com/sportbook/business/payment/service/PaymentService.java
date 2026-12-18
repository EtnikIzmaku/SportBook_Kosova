package com.sportbook.business.payment.service;

import com.sportbook.business.payment.model.Payment;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {

    Payment simulatePayment(
            int bookingID, int pRuleID, BigDecimal amount, String currency, String method, boolean simulateFailure);

    Payment refundPayment(int paymentID, int userID, BigDecimal amount);

    List<Payment> getPaymentsForUser(int userID);
}
