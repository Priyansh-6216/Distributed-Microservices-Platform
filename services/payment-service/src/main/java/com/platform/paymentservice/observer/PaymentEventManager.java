package com.platform.paymentservice.observer;

import com.platform.paymentservice.model.Payment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Observer Pattern — Subject that manages observers and broadcasts events.
 */
@Component
public class PaymentEventManager {

    private final List<PaymentObserver> observers;

    @Autowired
    public PaymentEventManager(List<PaymentObserver> observers) {
        this.observers = observers;
    }

    public void notifyPaymentSuccess(Payment payment) {
        for (PaymentObserver observer : observers) {
            observer.onPaymentSuccess(payment);
        }
    }

    public void notifyPaymentFailure(Payment payment, String reason) {
        for (PaymentObserver observer : observers) {
            observer.onPaymentFailure(payment, reason);
        }
    }
}
