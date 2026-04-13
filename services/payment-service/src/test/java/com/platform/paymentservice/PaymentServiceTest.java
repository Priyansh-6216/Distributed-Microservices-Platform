package com.platform.paymentservice;

import com.platform.paymentservice.dto.PaymentRequestDto;
import com.platform.paymentservice.model.Payment;
import com.platform.paymentservice.model.PaymentMethod;
import com.platform.paymentservice.model.PaymentStatus;
import com.platform.paymentservice.observer.PaymentEventManager;
import com.platform.paymentservice.repository.PaymentRepository;
import com.platform.paymentservice.service.PaymentService;
import com.platform.paymentservice.strategy.PaymentStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentStrategy creditCardStrategy;

    @Mock
    private PaymentEventManager eventManager;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(paymentService, "paymentStrategies", List.of(creditCardStrategy));
    }

    @Test
    void processPayment_Success() {
        PaymentRequestDto req = new PaymentRequestDto();
        req.setOrderId(100L);
        req.setAmount(new BigDecimal("150.00"));
        req.setMethod(PaymentMethod.CREDIT_CARD);

        when(creditCardStrategy.supports(PaymentMethod.CREDIT_CARD)).thenReturn(true);
        when(creditCardStrategy.processPayment(any(Payment.class))).thenReturn(true);
        
        Payment savedPayment = new Payment();
        savedPayment.setId(1L);
        savedPayment.setStatus(PaymentStatus.COMPLETED);
        
        when(paymentRepository.save(any(Payment.class))).thenReturn(savedPayment);

        Payment result = paymentService.processPayment(req);

        assertEquals(PaymentStatus.COMPLETED, result.getStatus());
        verify(eventManager).notifyPaymentSuccess(savedPayment);
    }
}
