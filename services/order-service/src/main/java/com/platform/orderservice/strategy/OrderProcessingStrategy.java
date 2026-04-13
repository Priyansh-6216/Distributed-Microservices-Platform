package com.platform.orderservice.strategy;

import com.platform.orderservice.model.Order;

/**
 * Strategy Pattern — Interface for different order processing algorithms.
 */
public interface OrderProcessingStrategy {
    void process(Order order);
    boolean supports(Order order);
}
