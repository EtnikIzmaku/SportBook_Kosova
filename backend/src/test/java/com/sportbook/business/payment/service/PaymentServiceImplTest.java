package com.sportbook.business.payment.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.sportbook.business.booking.service.BookingService;
import com.sportbook.business.payment.model.Payment;
import com.sportbook.business.payment.model.PaymentStatus;
import com.sportbook.data.payment.entity.PaymentEntity;
import com.sportbook.data.payment.entity.PriceRuleEntity;
import com.sportbook.data.payment.mapper.PaymentMapper;
import com.sportbook.data.payment.repository.PaymentRepository;
import com.sportbook.data.payment.repository.PriceRuleRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PaymentServiceImplTest {

    private PaymentRepository paymentRepository;
    private PriceRuleRepository priceRuleRepository;
    private BookingService bookingService;
    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        paymentRepository = mock(PaymentRepository.class);
        priceRuleRepository = mock(PriceRuleRepository.class);
        bookingService = mock(BookingService.class);
        paymentService = new PaymentServiceImpl(paymentRepository, new PaymentMapper(),
                priceRuleRepository, bookingService);

        PriceRuleEntity priceRule = new PriceRuleEntity();
        priceRule.setCurrency("EUR");
        when(priceRuleRepository.findById(5)).thenReturn(Optional.of(priceRule));
        when(paymentRepository.save(any(PaymentEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void successfulSimulationConfirmsBooking() {
        Payment payment = paymentService.simulatePayment(
                12, 5, new BigDecimal("20.00"), "EUR", "CARD", false);

        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
        verify(bookingService).confirmBooking(12);
        verifyNoMoreInteractions(bookingService);
    }

    @Test
    void failedSimulationCancelsPendingBooking() {
        Payment payment = paymentService.simulatePayment(
                12, 5, new BigDecimal("20.00"), "EUR", "CARD", true);

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        verify(bookingService).cancelPendingBooking(12, "Payment failed");
        verifyNoMoreInteractions(bookingService);
    }

    @Test
    void secondSimulationIsRejectedWhenBookingAlreadyHasSuccessfulPayment() {
        when(paymentRepository.existsByBookingIDAndStatus(12, PaymentStatus.SUCCESS.name()))
                .thenReturn(true);

        assertThrows(IllegalStateException.class, () -> paymentService.simulatePayment(
                12, 5, new BigDecimal("20.00"), "EUR", "CARD", false));

        verify(paymentRepository, never()).save(any(PaymentEntity.class));
        verifyNoMoreInteractions(bookingService);
    }
}
