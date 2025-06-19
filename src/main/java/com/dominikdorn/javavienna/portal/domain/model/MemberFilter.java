package com.dominikdorn.javavienna.portal.domain.model;

/**
 * Domain-specific filter for querying members
 * This avoids exposing JPA Specification in the port interface
 */
public record MemberFilter(
    String name,
    String email,
    String meetupId
) {
    /**
     * Create an empty filter (matches all)
     */
    public static MemberFilter empty() {
        return new MemberFilter(null, null, null);
    }
    
    /**
     * Check if this filter has any criteria
     */
    public boolean hasAnyFilter() {
        return name != null || email != null || meetupId != null;
    }
}