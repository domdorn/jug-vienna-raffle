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
    
    /**
     * Role for speakers who can submit and manage talk proposals
     */
    public static final String ROLE_SPEAKER = "SPEAKER";
    
    /**
     * Role for moderators (co-organizers) with elevated permissions
     */
    public static final String ROLE_MODERATOR = "MODERATOR";
    
    /**
     * Role for members of the Meetup group
     */
    public static final String ROLE_MEMBER = "MEMBER";
    
    private RoleConstants() {
        // Private constructor to prevent instantiation
    }
}