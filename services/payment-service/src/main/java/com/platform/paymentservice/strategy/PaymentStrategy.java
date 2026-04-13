package com.platform.paymentservice.strategy;

import com.platform.paymentservice.model.Payment;
import com.platform.paymentservice.model.PaymentMethod;

/**
 * Strategy Pattern — Interface for different payment processing algorithms.
 */
public interface PaymentStrategy {
    boolean processPayment(Payment payment);
    boolean supports(PaymentMethod method);
}
