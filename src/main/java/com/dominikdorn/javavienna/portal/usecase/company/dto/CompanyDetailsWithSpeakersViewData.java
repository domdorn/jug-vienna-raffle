package com.dominikdorn.javavienna.portal.usecase.company.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * View data for displaying company details with speakers.
 */
public record CompanyDetailsWithSpeakersViewData(
    CompanyDetails company,
    List<SpeakerWithEmployment> currentSpeakers,
    List<SpeakerWithEmployment> pastSpeakersWithTalks
) {
    
    /**
     * Company details.
     */
    public record CompanyDetails(
        Long id,
        String name,
        String description,
        String logoUrl,
        UUID logoImageUuid,
        String websiteUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {}
    
    /**
     * Speaker information with employment details.
     */
    public record SpeakerWithEmployment(
        Long speakerId,
        String speakerName,
        String speakerBio,
        String linkedinUrl,
        String githubHandle,
        String jobTitle,
        LocalDate startDate,
        LocalDate endDate,
        boolean current,
        int talkCount,
        List<TalkSummary> talks
    ) {}
    
    /**
     * Talk summary information.
     */
    public record TalkSummary(
        Long talkId,
        String title,
        Long eventId,
        OffsetDateTime eventDate,
        boolean duringEmployment
    ) {}
}