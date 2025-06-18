package com.dominikdorn.javavienna.portal.security.constants;

/**
 * Constants for application security roles.
 * These constants should be used when defining security annotations and access controls.
 */
public final class RoleConstants {
    
    /**
     * Role for administrators with full access to the application
     */
    public static final String ROLE_ADMIN = "ADMIN";
    
    /**
     * Role for regular users with limited access
     */
    public static final String ROLE_USER = "USER";
    
    private RoleConstants() {
        // Private constructor to prevent instantiation
    }
}