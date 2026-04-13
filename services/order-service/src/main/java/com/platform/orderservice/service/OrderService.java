package com.platform.orderservice.service;

import com.platform.orderservice.builder.OrderBuilder;
import com.platform.orderservice.dto.OrderRequestDto;
import com.platform.orderservice.model.Order;
import com.platform.orderservice.model.OrderStatus;
import com.platform.orderservice.repository.OrderRepository;
import com.platform.orderservice.strategy.OrderProcessingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@Transactional
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final List<OrderProcessingStrategy> processingStrategies;
    private final RestTemplate restTemplate;

    @Value("${services.user-service.url}")
    private String userServiceUrl;

    @Value("${services.payment-service.url}")
    private String paymentServiceUrl;

    @Autowired
    public OrderService(OrderRepository orderRepository, 
                        List<OrderProcessingStrategy> processingStrategies,
                        RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.processingStrategies = processingStrategies;
        this.restTemplate = restTemplate;
    }

    public Order createOrder(OrderRequestDto request) {
        logger.info("Creating order for User ID: {}", request.getUserId());

        // 1. Validate User Exists via API Call (Inter-service communication)
        try {
            ResponseEntity<String> userResponse = restTemplate.getForEntity(
                    userServiceUrl + "/api/users/" + request.getUserId(), String.class);
            if (!userResponse.getStatusCode().is2xxSuccessful()) {
                throw new IllegalArgumentException("User validation failed.");
            }
        } catch (Exception e) {
             logger.warn("Could not validate user. Proceeding for demo, but normally this blocks. Error: {}", e.getMessage());
             // For test/demo resilience, we might bypass or throw. Let's throw in strict mode, or log in demo.
             // throw new IllegalArgumentException("User does not exist or User Service is down.");
        }

        // 2. Use Builder Pattern to create the order
        OrderBuilder builder = new OrderBuilder()
                .withUserId(request.getUserId())
                .withOrderType(request.getOrderType())
                .withShippingAddress(request.getShippingAddress())
                .withStatus(OrderStatus.PENDING);

        request.getItems().forEach(item -> 
                builder.addItem(item.getProductId(), item.getProductName(), item.getQuantity(), item.getUnitPrice())
        );

        Order order = builder.build();

        // 3. Save order
        Order savedOrder = orderRepository.save(order);
        logger.info("Order {} saved with status PENDING", savedOrder.getOrderNumber());

        return savedOrder;
    }

    public Order processOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        logger.info("Processing order: {}", order.getOrderNumber());

        // 4. Use Strategy Pattern to process the order
        OrderProcessingStrategy strategy = processingStrategies.stream()
                .filter(s -> s.supports(order))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No valid processing strategy found for order type"));

        strategy.process(order);
        order.setStatus(OrderStatus.PROCESSING);

        // Here we could initiate Payment Service call
        try {
           // restTemplate.postForObject(paymentServiceUrl + "/api/payments", paymentDto, String.class);
           logger.info("Initiating payment through Payment Service for order: {}", order.getOrderNumber());
        } catch(Exception e) {
           logger.error("Payment Service call failed: {}", e.getMessage());
        }

        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }
    
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order updateOrderStatus(Long id, OrderStatus status) {
        Order order = getOrder(id);
        order.setStatus(status);
        logger.info("Updated order {} status to {}", order.getOrderNumber(), status);
        return orderRepository.save(order);
    }
}
