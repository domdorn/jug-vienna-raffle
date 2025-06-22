package com.dominikdorn.javavienna.portal.usecase.company.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * View data for displaying companies with their statistics.
 */
public record CompanyListWithStatsViewData(
    List<CompanyWithStats> companies
) {
    
    /**
     * Company data with calculated statistics.
     */
    public record CompanyWithStats(
        Long id,
        String name,
        String description,
        String logoUrl,
        String websiteUrl,
        int currentSpeakerCount,
        int totalSpeakerCount,
        int totalTalkCount,
        boolean isCurrentSponsor,
        boolean wasSponsor,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {}
}