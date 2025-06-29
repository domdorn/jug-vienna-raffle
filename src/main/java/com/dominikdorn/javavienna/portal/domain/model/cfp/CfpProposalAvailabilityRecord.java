package com.dominikdorn.javavienna.portal.domain.model.cfp;

import java.time.OffsetDateTime;

public record CfpProposalAvailabilityRecord(
    Long id,
    Long cfpProposalId,
    Long cfpEventDateId,
    boolean isAvailable,
    String availabilityNotes,
    OffsetDateTime createdAt
) {
    
    public static CfpProposalAvailabilityRecord createNew(
        Long cfpProposalId,
        Long cfpEventDateId,
        boolean isAvailable,
        String availabilityNotes
    ) {
        return new CfpProposalAvailabilityRecord(
            null,
            cfpProposalId,
            cfpEventDateId,
            isAvailable,
            availabilityNotes,
            OffsetDateTime.now()
        );
    }
}