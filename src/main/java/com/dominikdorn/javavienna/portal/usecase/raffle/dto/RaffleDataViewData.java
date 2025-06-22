package com.dominikdorn.javavienna.portal.usecase.raffle.dto;

import java.util.List;
import java.util.Map;

/**
 * View data for the raffle UI containing all necessary information.
 */
public record RaffleDataViewData(
    Long eventId,
    String eventTitle,
    List<PrizeData> availablePrizes,
    Map<String, ParticipantData> allParticipants,
    List<String> eligibleParticipantIds
) {
    
    /**
     * Prize information for the raffle.
     */
    public record PrizeData(
        Long id,
        String name,
        String description,
        String voucherCode
    ) {}
    
    /**
     * Participant information for the raffle.
     */
    public record ParticipantData(
        Long id,
        String meetupId,
        String name,
        boolean hasEnteredRaffle,
        boolean isOrganizer,
        String rsvpStatus,
        String attendanceStatus,
        boolean hasWonPrize
    ) {}
}