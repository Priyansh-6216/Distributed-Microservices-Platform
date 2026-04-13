package com.platform.orderservice.model;

public enum OrderStatus {
    PENDING("Pending", "Order created, awaiting payment"),
    PAYMENT_FAILED("Payment Failed", "Payment processing failed"),
    PROCESSING("Processing", "Payment successful, preparing order"),
    SHIPPED("Shipped", "Order has been dispatched"),
    DELIVERED("Delivered", "Order delivered to customer"),
    CANCELLED("Cancelled", "Order was cancelled");

    private final String displayName;
    private final String description;

    OrderStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
}
