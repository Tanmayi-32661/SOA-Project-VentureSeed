package com.ventureseed.payment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaymentControllerTest {
    private PaymentRepository payments;
    private PaymentController controller;

    @BeforeEach
    void setUp() {
        payments = mock(PaymentRepository.class);
        controller = new PaymentController(payments);
    }

    @Test
    void successfulMockPaymentPersistsTransactionReference() {
        when(payments.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Payment payment = controller.process(Map.of(
                "userId", 8,
                "campaignId", 12,
                "amount", 250,
                "paymentMethod", "UPI"
        ));

        assertEquals(8L, payment.getUserId());
        assertEquals(12L, payment.getCampaignId());
        assertEquals(250, payment.getAmount());
        assertEquals("UPI", payment.getMethod());
        assertEquals("SUCCESS", payment.getStatus());
        org.junit.jupiter.api.Assertions.assertTrue(payment.getTransactionRef().startsWith("MOCK-"));
    }

    @Test
    void forcedPaymentFailureHasNoSuccessfulTransactionReference() {
        when(payments.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Payment payment = controller.process(Map.of(
                "userId", 8,
                "campaignId", 12,
                "amount", 250,
                "forceFailure", true
        ));

        assertEquals("FAILED", payment.getStatus());
        assertEquals("UPI", payment.getMethod());
        assertNull(payment.getTransactionRef());
    }

    @Test
    void nonPositivePaymentAmountIsRejectedWithoutPersistence() {
        assertThrows(
                IllegalArgumentException.class,
                () -> controller.process(Map.of(
                        "userId", 8,
                        "campaignId", 12,
                        "amount", 0
                ))
        );

        verify(payments, never()).save(any());
    }

    @Test
    void onlyAdministratorCanRefundPayment() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controller.refund(45L, "BACKER")
        );

        assertEquals(403, error.getStatusCode().value());
        verify(payments, never()).findById(any());
    }

    @Test
    void administratorRefundsExistingPayment() {
        Payment payment = new Payment();
        payment.setStatus("SUCCESS");
        when(payments.findById(45L)).thenReturn(Optional.of(payment));
        when(payments.save(payment)).thenReturn(payment);

        Payment refunded = controller.refund(45L, "ADMIN");

        assertEquals("REFUNDED", refunded.getStatus());
        verify(payments).save(payment);
    }

    @Test
    void paymentOwnerCanReadTheirPayment() {
        Payment payment = new Payment();
        payment.setUserId(8L);
        when(payments.findById(45L)).thenReturn(Optional.of(payment));

        assertEquals(payment, controller.get(45L, 8L, "BACKER"));
    }

    @Test
    void differentUserCannotReadPayment() {
        Payment payment = new Payment();
        payment.setUserId(8L);
        when(payments.findById(45L)).thenReturn(Optional.of(payment));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controller.get(45L, 9L, "BACKER")
        );

        assertEquals(403, error.getStatusCode().value());
    }
}
