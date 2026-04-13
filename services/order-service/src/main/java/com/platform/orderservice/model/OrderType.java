package com.platform.orderservice.model;

public enum OrderType {
    STANDARD("Standard Order", "Regular physical product delivery"),
    EXPRESS("Express Order", "Priority physical product delivery"),
    DIGITAL("Digital Order", "Digital product with immediate access"),
    BULK("Bulk Order", "Large quantity business-to-business order");

    private final String displayName;
    private final String description;

    OrderType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
}
