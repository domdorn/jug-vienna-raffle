package com.dominikdorn.javavienna.portal.domain.model;

import java.time.OffsetDateTime;

/**
 * Immutable domain object representing a member
 */
public record MemberRecord(
    Long id,
    String meetupId,
    String name,
    String email,
    String photoUrl,
    OffsetDateTime lastUpdated
) {
    /**
     * Create a simplified version with only essential info
     */
    public static MemberRecord simple(Long id, String meetupId, String name) {
        return new MemberRecord(id, meetupId, name, null, null, null);
    }
    
    /**
     * Create a member with photo URL
     */
    public static MemberRecord withPhoto(Long id, String meetupId, String name, String photoUrl) {
        return new MemberRecord(id, meetupId, name, null, photoUrl, null);
    }
}