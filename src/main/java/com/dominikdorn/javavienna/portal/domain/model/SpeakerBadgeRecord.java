package com.dominikdorn.javavienna.portal.domain.model;

import java.time.LocalDateTime;

public record SpeakerBadgeRecord(
    Long id,
    String name,
    String description,
    String iconUrl,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static SpeakerBadgeRecord createNew(String name, String description, String iconUrl) {
        return new SpeakerBadgeRecord(null, name, description, iconUrl, null, null);
    }
}