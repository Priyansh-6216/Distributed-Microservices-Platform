package com.platform.orderservice;

import com.platform.orderservice.dto.OrderItemRequestDto;
import com.platform.orderservice.dto.OrderRequestDto;
import com.platform.orderservice.model.Order;
import com.platform.orderservice.model.OrderStatus;
import com.platform.orderservice.model.OrderType;
import com.platform.orderservice.repository.OrderRepository;
import com.platform.orderservice.service.OrderService;
import com.platform.orderservice.strategy.OrderProcessingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderProcessingStrategy standardProcessingStrategy;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OrderService orderService;

    private OrderRequestDto orderRequestDto;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(orderService, "userServiceUrl", "http://localhost:8081");
        ReflectionTestUtils.setField(orderService, "paymentServiceUrl", "http://localhost:8083");

        orderRequestDto = new OrderRequestDto();
        orderRequestDto.setUserId(1L);
        orderRequestDto.setOrderType(OrderType.STANDARD);
        orderRequestDto.setShippingAddress("123 Main St");
        
        OrderItemRequestDto item = new OrderItemRequestDto();
        item.setProductId("P123");
        item.setProductName("Laptop");
        item.setQuantity(1);
        item.setUnitPrice(new BigDecimal("999.99"));
        
        orderRequestDto.setItems(Collections.singletonList(item));

        // Let the injected list contain our mock
        ReflectionTestUtils.setField(orderService, "processingStrategies", List.of(standardProcessingStrategy));
    }

    @Test
    void createOrder_Success() {
        when(restTemplate.getForEntity(anyString(), eq(String.class)))
                .thenReturn(new ResponseEntity<>("User OK", HttpStatus.OK));
                
        Order savedOrder = new Order();
        savedOrder.setId(1L);
        savedOrder.setOrderNumber("ORD123");
        
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        Order result = orderService.createOrder(orderRequestDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void processOrder_Success() {
        Order mockOrder = new Order();
        mockOrder.setId(1L);
        mockOrder.setOrderType(OrderType.STANDARD);
        mockOrder.setStatus(OrderStatus.PENDING);
        
        when(orderRepository.findById(1L)).thenReturn(Optional.of(mockOrder));
        when(standardProcessingStrategy.supports(mockOrder)).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenReturn(mockOrder);

        Order processed = orderService.processOrder(1L);

        verify(standardProcessingStrategy).process(mockOrder);
        assertEquals(OrderStatus.PROCESSING, processed.getStatus());
    }
}
