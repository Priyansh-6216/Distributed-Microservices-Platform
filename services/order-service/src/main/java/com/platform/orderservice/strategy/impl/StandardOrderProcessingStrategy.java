package com.platform.orderservice.strategy.impl;

import com.platform.orderservice.model.Order;
import com.platform.orderservice.model.OrderType;
import com.platform.orderservice.strategy.OrderProcessingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Strategy Pattern implementation for Standard orders.
 */
@Component
public class StandardOrderProcessingStrategy implements OrderProcessingStrategy {

    private static final Logger logger = LoggerFactory.getLogger(StandardOrderProcessingStrategy.class);

    @Override
    public void process(Order order) {
        logger.info("Processing Standard Order {}. Sending to warehouse for standard shipping packaging.", order.getOrderNumber());
        // Integration with warehouse system logic goes here
    }

    @Override
    public boolean supports(Order order) {
        return order.getOrderType() == OrderType.STANDARD;
    }
}
