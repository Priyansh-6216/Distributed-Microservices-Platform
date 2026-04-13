package com.platform.paymentservice.observer;

import com.platform.paymentservice.model.Payment;

/**
 * Observer Pattern — Interface for observers listening to payment events.
 */
public interface PaymentObserver {
    void onPaymentSuccess(Payment payment);
    void onPaymentFailure(Payment payment, String reason);
}
