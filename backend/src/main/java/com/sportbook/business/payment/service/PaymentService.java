package com.sportbook.business.payment.service;

import com.sportbook.business.payment.model.Payment;
import java.math.BigDecimal;

public interface PaymentService {

    Payment simulatePayment(
            int bookingID, int pRuleID, BigDecimal amount, String currency, String method, boolean simulateFailure);

    Payment refundPayment(int paymentID, int userID, BigDecimal amount);
}
