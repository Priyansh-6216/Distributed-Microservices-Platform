package com.platform.paymentservice.observer.impl;

import com.platform.paymentservice.model.Payment;
import com.platform.paymentservice.observer.PaymentObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Observer Pattern — Notifies Order Service on payment updates.
 */
@Component
public class OrderServiceNotifier implements PaymentObserver {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceNotifier.class);

    private final RestTemplate restTemplate;
    
    @Value("${services.order-service.url}")
    private String orderServiceUrl;

    @Autowired
    public OrderServiceNotifier(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void onPaymentSuccess(Payment payment) {
        logger.info("OrderServiceNotifier: Payment successful. Notifying Order Service to update status to PROCESSING for Order {}", payment.getOrderId());
        try {
            restTemplate.put(orderServiceUrl + "/api/orders/" + payment.getOrderId() + "/status?status=PROCESSING", null);
        } catch (Exception e) {
            logger.error("Failed to notify Order Service: {}", e.getMessage());
        }
    }

    @Override
    public void onPaymentFailure(Payment payment, String reason) {
        logger.warn("OrderServiceNotifier: Payment failed. Notifying Order Service to update status to PAYMENT_FAILED for Order {}", payment.getOrderId());
        try {
            restTemplate.put(orderServiceUrl + "/api/orders/" + payment.getOrderId() + "/status?status=PAYMENT_FAILED", null);
        } catch (Exception e) {
            logger.error("Failed to notify Order Service: {}", e.getMessage());
        }
    }
}
