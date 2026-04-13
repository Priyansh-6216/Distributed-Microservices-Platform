package com.platform.orderservice.strategy.impl;

import com.platform.orderservice.model.Order;
import com.platform.orderservice.model.OrderType;
import com.platform.orderservice.strategy.OrderProcessingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Strategy Pattern implementation for Express orders.
 */
@Component
public class ExpressOrderProcessingStrategy implements OrderProcessingStrategy {

    private static final Logger logger = LoggerFactory.getLogger(ExpressOrderProcessingStrategy.class);

    @Override
    public void process(Order order) {
        logger.info("Processing Express Order {}. Informing courier for same-day priority pickup.", order.getOrderNumber());
        // Logic for priority queueing goes here
    }

    @Override
    public boolean supports(Order order) {
        return order.getOrderType() == OrderType.EXPRESS;
    }
}
