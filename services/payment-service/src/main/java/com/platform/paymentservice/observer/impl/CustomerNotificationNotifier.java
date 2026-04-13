package com.platform.paymentservice.observer.impl;

import com.platform.paymentservice.model.Payment;
import com.platform.paymentservice.observer.PaymentObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

/**
 * Observer Pattern — Notifies Notification Service on payment updates.
 */
@Component
public class CustomerNotificationNotifier implements PaymentObserver {

    private static final Logger logger = LoggerFactory.getLogger(CustomerNotificationNotifier.class);

    private final RestTemplate restTemplate;

    @Value("${services.notification-service.url}")
    private String notificationServiceUrl;

    @Autowired
    public CustomerNotificationNotifier(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void onPaymentSuccess(Payment payment) {
        logger.info("CustomerNotificationNotifier: Payment successful. Triggering email receipt for Payment {}", payment.getId());
        sendNotificationRequest("payment_success", payment);
    }

    @Override
    public void onPaymentFailure(Payment payment, String reason) {
        logger.info("CustomerNotificationNotifier: Payment failed. Triggering failure generic email for Payment {}", payment.getId());
        sendNotificationRequest("payment_failed", payment);
    }

    private void sendNotificationRequest(String eventType, Payment payment) {
        try {
            Map<String, Object> req = new HashMap<>();
            req.put("orderId", payment.getOrderId());
            req.put("paymentId", payment.getId());
            req.put("amount", payment.getAmount());
            req.put("eventType", eventType);

            // Using mock email string as we don't fetch user directly in PaymentService currently,
            // the NotificationService or OrderService might handle user details lookup.
            restTemplate.postForObject(notificationServiceUrl + "/api/notifications/email", req, String.class);
        } catch (Exception e) {
            logger.error("Failed to notify Notification Service: {}", e.getMessage());
        }
    }
}
