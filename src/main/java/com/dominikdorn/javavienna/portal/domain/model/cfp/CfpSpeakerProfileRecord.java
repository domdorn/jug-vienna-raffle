package com.dominikdorn.javavienna.portal.domain.model.cfp;

import java.time.OffsetDateTime;

public record CfpSpeakerProfileRecord(
    Long id,
    String userId,  // Keycloak user ID
    String name,
    String email,
    String bio,
    String githubHandle,
    String linkedinUrl,
    String twitterHandle,
    String profilePicUrl,
    Long speakerId,  // Link to main speaker table if they become a real speaker
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {}