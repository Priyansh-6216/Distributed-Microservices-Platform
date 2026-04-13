package com.platform.paymentservice.strategy.impl;

import com.platform.paymentservice.model.Payment;
import com.platform.paymentservice.model.PaymentMethod;
import com.platform.paymentservice.strategy.PaymentStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PayPalPaymentStrategy implements PaymentStrategy {

    private static final Logger logger = LoggerFactory.getLogger(PayPalPaymentStrategy.class);

    @Override
    public boolean processPayment(Payment payment) {
        logger.info("Processing PayPal Payment for Order {}. Redirecting to PayPal APIs...", payment.getOrderId());
        // Simulating a successful gateway transaction
        payment.setTransactionId("PP-" + System.currentTimeMillis());
        return true;
    }

    @Override
    public boolean supports(PaymentMethod method) {
        return method == PaymentMethod.PAYPAL;
    }
}
