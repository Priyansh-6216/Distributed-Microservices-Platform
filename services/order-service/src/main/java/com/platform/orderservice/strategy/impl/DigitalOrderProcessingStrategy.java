package com.platform.orderservice.strategy.impl;

import com.platform.orderservice.model.Order;
import com.platform.orderservice.model.OrderType;
import com.platform.orderservice.strategy.OrderProcessingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Strategy Pattern implementation for Digital orders.
 */
@Component
public class DigitalOrderProcessingStrategy implements OrderProcessingStrategy {

    private static final Logger logger = LoggerFactory.getLogger(DigitalOrderProcessingStrategy.class);

    @Override
    public void process(Order order) {
        logger.info("Processing Digital Order {}. Generating download links and emailing access keys.", order.getOrderNumber());
        // Logic for digital rights management and link generation goes here
    }

    @Override
    public boolean supports(Order order) {
        return order.getOrderType() == OrderType.DIGITAL;
    }
}
