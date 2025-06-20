package com.dominikdorn.javavienna.portal.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SpeakerCompanyRecord(
    Long id,
    Long speakerId,
    Long companyId,
    LocalDate startDate,
    LocalDate endDate,
    String jobTitle,
    Boolean current,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    
    /**
     * Create a new speaker-company relationship
     */
    public static SpeakerCompanyRecord createNew(
            Long speakerId, 
            Long companyId, 
            LocalDate startDate, 
            LocalDate endDate, 
            String jobTitle,
            Boolean current) {
        return new SpeakerCompanyRecord(
            null,
            speakerId,
            companyId,
            startDate,
            endDate,
            jobTitle,
            current,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
    
    /**
     * Check if this relationship was active at a given date
     */
    public boolean wasActiveAt(LocalDate date) {
        if (startDate != null && date.isBefore(startDate)) {
            return false;
        }
        if (endDate != null && date.isAfter(endDate)) {
            return false;
        }
        return true;
    }
}