package com.platform.paymentservice.strategy.impl;

import com.platform.paymentservice.model.Payment;
import com.platform.paymentservice.model.PaymentMethod;
import com.platform.paymentservice.strategy.PaymentStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CreditCardPaymentStrategy implements PaymentStrategy {

    private static final Logger logger = LoggerFactory.getLogger(CreditCardPaymentStrategy.class);

    @Override
    public boolean processPayment(Payment payment) {
        logger.info("Processing Credit Card Payment for Order {}. Interacting with Visa/Mastercard Gateway...", payment.getOrderId());
        // Simulating a successful gateway transaction
        payment.setTransactionId("CC-" + System.currentTimeMillis());
        return true;
    }

    @Override
    public boolean supports(PaymentMethod method) {
        return method == PaymentMethod.CREDIT_CARD;
    }
}
