package com.dominikdorn.javavienna.portal.usecase.event.dto;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Data transfer object containing all data needed to display the event detail view.
 */
public record EventDetailViewData(
    Long id,
    String title,
    String description,
    OffsetDateTime startDateTime,
    ZonedDateTime viennaStartTime,
    ZonedDateTime viennaEndTime,
    String duration,
    String venueType,
    String meetupEventUrl,
    List<TalkDetail> talks,
    boolean hasPrizes,
    List<SponsorInfo> sponsors
) {
    
    /**
     * Represents detailed information about a talk.
     */
    public record TalkDetail(
        Long id,
        String title,
        String description,
        Integer durationMinutes,
        List<SpeakerInfo> speakers,
        List<ResourceInfo> resources
    ) {}
    
    /**
     * Speaker information for display.
     */
    public record SpeakerInfo(
        Long id,
        String name,
        String bio,
        String profilePicUrl,
        java.util.UUID profileImageUuid,
        String companyName,
        String jobTitle,
        String linkedinUrl,
        String twitterHandle,
        String githubHandle,
        String websiteUrl
    ) {}
    
    /**
     * Resource information for talks.
     */
    public record ResourceInfo(
        String type,
        String url,
        String title,
        String displayTitle
    ) {}
    
    /**
     * Sponsor information for display.
     */
    public record SponsorInfo(
        Long companyId,
        String companyName,
        String logoUrl,
        java.util.UUID logoImageUuid,
        String websiteUrl,
        String sponsorshipLevel
    ) {}
}