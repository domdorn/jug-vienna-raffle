package com.dominikdorn.javavienna.portal.port.out;

import java.util.List;
import java.util.UUID;

public interface CompanyCardsQueryPort {
    record CompanyCard(
        Long id,
        String name,
        String logoUrl,
        UUID logoImageUuid,
        String websiteUrl,
        String description,
        boolean currentSponsor,
        boolean pastSponsor,
        List<CurrentSpeaker> currentSpeakers,
        int totalTalkCount
    ) {}
    
    record CurrentSpeaker(
        Long id,
        String name,
        String jobTitle,
        int talkCount
    ) {}
    
    List<CompanyCard> findAllCompaniesWithSpeakersAndStats();
    List<CompanyCard> findSponsorCompaniesWithSpeakersAndStats();
}