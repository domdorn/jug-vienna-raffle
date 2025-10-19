package com.dominikdorn.javavienna.portal.security;

/**
 * Security role constants used throughout the application.
 * These should match the roles configured in Keycloak.
 */
public final class Roles {

    /**
     * Administrator role - full access to all admin features
     */
    public static final String ADMIN = "ADMIN";

    /**
     * Speaker role - access to CFP (Call for Papers) features
     */
    public static final String SPEAKER = "SPEAKER";

    private Roles() {
        // Prevent instantiation
    }
}
