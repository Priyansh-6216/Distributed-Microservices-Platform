package com.platform.paymentservice.service;

import com.platform.paymentservice.dto.PaymentRequestDto;
import com.platform.paymentservice.model.Payment;
import com.platform.paymentservice.model.PaymentStatus;
import com.platform.paymentservice.observer.PaymentEventManager;
import com.platform.paymentservice.repository.PaymentRepository;
import com.platform.paymentservice.strategy.PaymentStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final List<PaymentStrategy> paymentStrategies;
    private final PaymentEventManager paymentEventManager;

    @Autowired
    public PaymentService(PaymentRepository paymentRepository, 
                          List<PaymentStrategy> paymentStrategies,
                          PaymentEventManager paymentEventManager) {
        this.paymentRepository = paymentRepository;
        this.paymentStrategies = paymentStrategies;
        this.paymentEventManager = paymentEventManager;
    }

    public Payment processPayment(PaymentRequestDto requestDto) {
        // Create initial payment record
        Payment payment = new Payment();
        payment.setOrderId(requestDto.getOrderId());
        payment.setAmount(requestDto.getAmount());
        payment.setMethod(requestDto.getMethod());
        payment.setStatus(PaymentStatus.PENDING);
        
        // Find suitable strategy
        PaymentStrategy strategy = paymentStrategies.stream()
                .filter(s -> s.supports(requestDto.getMethod()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported payment method: " + requestDto.getMethod()));

        boolean success = false;
        try {
            success = strategy.processPayment(payment);
        } catch (Exception e) {
            logger.error("Payment processing error: {}", e.getMessage());
        }

        if (success) {
            payment.setStatus(PaymentStatus.COMPLETED);
            payment = paymentRepository.save(payment);
            paymentEventManager.notifyPaymentSuccess(payment);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment = paymentRepository.save(payment);
            paymentEventManager.notifyPaymentFailure(payment, "Gateway rejected or timeout");
        }

        return payment;
    }

    @Transactional(readOnly = true)
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Payment not found"));
    }

    @Transactional(readOnly = true)
    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId).orElseThrow(() -> new IllegalArgumentException("Payment not found for order"));
    }

    public Payment refundPayment(Long id) {
        Payment payment = getPaymentById(id);
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Only completed payments can be refunded");
        }
        
        logger.info("Processing refund for Payment ID {}", id);
        // Refund logic over gateway would be here
        payment.setStatus(PaymentStatus.REFUNDED);
        return paymentRepository.save(payment);
    }
}
