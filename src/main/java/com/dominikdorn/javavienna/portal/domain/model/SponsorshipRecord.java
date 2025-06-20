package com.dominikdorn.javavienna.portal.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SponsorshipRecord(
    Long id,
    Long companyId,
    LocalDate fromDate,
    LocalDate toDate,
    String sponsorshipLevel,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static SponsorshipRecord createNew(Long companyId, LocalDate fromDate, LocalDate toDate, 
                                            String sponsorshipLevel, String notes) {
        return new SponsorshipRecord(
            null,
            companyId,
            fromDate,
            toDate,
            sponsorshipLevel,
            notes,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
    
    public boolean isActive() {
        LocalDate now = LocalDate.now();
        return (fromDate == null || !fromDate.isAfter(now)) && 
               (toDate == null || !toDate.isBefore(now));
    }
    
    public boolean isPast() {
        return toDate != null && toDate.isBefore(LocalDate.now());
    }
}