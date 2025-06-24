package com.dominikdorn.javavienna.portal.usecase.company.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * View data for displaying company cards with current speakers.
 */
public record CompanyCardsWithSpeakersViewData(
    List<CompanyCardData> companies
) {
    
    /**
     * Company card data with all information needed for display.
     */
    public record CompanyCardData(
        Long id,
        String name,
        String description,
        String logoUrl,
        UUID logoImageUuid,
        String websiteUrl,
        int totalTalkCount,
        boolean isCurrentSponsor,
        boolean wasSponsor,
        List<CurrentSpeakerData> currentSpeakers
    ) {}
    
    /**
     * Current speaker information for display on company card.
     */
    public record CurrentSpeakerData(
        Long speakerId,
        String speakerName,
        String jobTitle,
        int talkCount
    ) {}
}