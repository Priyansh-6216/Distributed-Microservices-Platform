package com.platform.orderservice.builder;

import com.platform.orderservice.model.Order;
import com.platform.orderservice.model.OrderItem;
import com.platform.orderservice.model.OrderStatus;
import com.platform.orderservice.model.OrderType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder Pattern — Dynamically constructs complex Order objects.
 * Ensure attributes like items properly update the total sum.
 */
public class OrderBuilder {
    private final Order order;
    private final List<OrderItem> items;

    public OrderBuilder() {
        this.order = new Order();
        this.items = new ArrayList<>();
    }

    public OrderBuilder withUserId(Long userId) {
        this.order.setUserId(userId);
        return this;
    }

    public OrderBuilder withOrderType(OrderType orderType) {
        this.order.setOrderType(orderType);
        return this;
    }

    public OrderBuilder withStatus(OrderStatus status) {
        this.order.setStatus(status);
        return this;
    }

    public OrderBuilder withShippingAddress(String shippingAddress) {
        this.order.setShippingAddress(shippingAddress);
        return this;
    }

    public OrderBuilder addItem(String productId, String productName, int quantity, BigDecimal unitPrice) {
        OrderItem item = new OrderItem(productId, productName, quantity, unitPrice);
        this.items.add(item);
        return this;
    }

    public Order build() {
        if (order.getUserId() == null) {
            throw new IllegalStateException("User ID is required to build an order.");
        }
        if (order.getOrderType() == null) {
            throw new IllegalStateException("Order Type is required to build an order.");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("An order must have at least one item.");
        }
        
        order.setItems(items); // Automatically updates totalAmount via addItem logic
        return order;
    }
}
