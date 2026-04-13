package com.platform.userservice.model;

/**
 * Enum representing different user roles in the platform.
 * Used by the Factory Pattern to create different user types.
 */
public enum UserRole {
    CUSTOMER("Customer", "Standard platform customer"),
    ADMIN("Administrator", "Platform administrator with full access"),
    VENDOR("Vendor", "Product/service vendor"),
    SUPPORT("Support Agent", "Customer support representative");

    private final String displayName;
    private final String description;

    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
}
