package com.platform.userservice.factory;

import com.platform.userservice.model.User;
import com.platform.userservice.model.UserRole;

/**
 * Factory Pattern — Creates User objects based on role type.
 * 
 * This demonstrates the Factory Design Pattern where the creation logic
 * is centralized and the client code doesn't need to know the specifics
 * of how different user types are configured.
 * 
 * Benefits:
 * - Centralizes user creation logic
 * - Easy to add new user types
 * - Consistent initialization across the application
 */
public class UserFactory {

    /**
     * Creates a User with role-specific default configurations.
     *
     * @param username  The username
     * @param email     The email address
     * @param password  The password (should be encoded before storage)
     * @param firstName The first name
     * @param lastName  The last name
     * @param role      The user role determining the type of user
     * @return A fully configured User object
     */
    public static User createUser(String username, String email, String password, 
                                   String firstName, String lastName, UserRole role) {
        User user = new User(username, email, password, firstName, lastName, role);

        // Apply role-specific configurations
        switch (role) {
            case ADMIN:
                configureAdmin(user);
                break;
            case VENDOR:
                configureVendor(user);
                break;
            case SUPPORT:
                configureSupport(user);
                break;
            case CUSTOMER:
            default:
                configureCustomer(user);
                break;
        }

        return user;
    }

    /**
     * Creates a standard customer user with default settings.
     */
    public static User createCustomer(String username, String email, String password, 
                                       String firstName, String lastName) {
        return createUser(username, email, password, firstName, lastName, UserRole.CUSTOMER);
    }

    /**
     * Creates an admin user with elevated privileges.
     */
    public static User createAdmin(String username, String email, String password, 
                                    String firstName, String lastName) {
        return createUser(username, email, password, firstName, lastName, UserRole.ADMIN);
    }

    /**
     * Creates a vendor user for business partners.
     */
    public static User createVendor(String username, String email, String password, 
                                     String firstName, String lastName) {
        return createUser(username, email, password, firstName, lastName, UserRole.VENDOR);
    }

    // Private configuration methods for each role type
    private static void configureAdmin(User user) {
        user.setActive(true);
        // Admins get full access by default
    }

    private static void configureCustomer(User user) {
        user.setActive(true);
        // Customers start with standard access
    }

    private static void configureVendor(User user) {
        user.setActive(false); // Vendors need approval before activation
    }

    private static void configureSupport(User user) {
        user.setActive(true);
        // Support agents get customer-facing access
    }
}
