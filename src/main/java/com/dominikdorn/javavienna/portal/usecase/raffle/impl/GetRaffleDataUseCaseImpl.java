package com.dominikdorn.javavienna.portal.usecase.raffle.impl;

import com.dominikdorn.javavienna.portal.domain.model.*;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.port.out.PrizePort;
import com.dominikdorn.javavienna.portal.usecase.raffle.GetRaffleDataUseCase;
import com.dominikdorn.javavienna.portal.usecase.raffle.dto.RaffleDataViewData;
import com.dominikdorn.javavienna.portal.usecase.raffle.dto.RaffleDataViewData.ParticipantData;
import com.dominikdorn.javavienna.portal.usecase.raffle.dto.RaffleDataViewData.PrizeData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetRaffleDataUseCaseImpl implements GetRaffleDataUseCase {
    
    private final EventDraftPort eventDraftPort;
    private final MeetupPort meetupPort;
    private final PrizePort prizePort;
    
    @Override
    public RaffleDataViewData execute(Input input) {
        // Get event draft
        EventDraftRecord eventDraft = eventDraftPort.getEventDraftById(input.eventId())
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + input.eventId()));
        
        // Get available prizes for the event (not yet won)
        List<PrizeRecord> prizes = prizePort.findByEventId(input.eventId());
        List<PrizeData> availablePrizes = prizes.stream()
            .filter(prize -> prize.winner() == null)
            .map(this::toPrizeData)
            .collect(Collectors.toList());
        
        // If no prizes available, return early
        if (availablePrizes.isEmpty()) {
            return new RaffleDataViewData(
                input.eventId(),
                eventDraft.title(),
                availablePrizes,
                new HashMap<>(),
                List.of()
            );
        }
        
        // Get all participants if the event has a meetup ID
        Map<String, ParticipantData> allParticipants = new HashMap<>();
        List<String> eligibleParticipantIds = List.of();
        
        if (eventDraft.meetupEventId() != null) {
            Optional<EventRecord> eventOpt = meetupPort.getEventByMeetupId(eventDraft.meetupEventId());
            if (eventOpt.isPresent()) {
                EventRecord event = eventOpt.get();
                List<ParticipantRecord> participants = meetupPort.getParticipantsForEvent(event);
                
                // Create participant map and filter eligible ones
                for (ParticipantRecord participant : participants) {
                    if (participant.member() != null && participant.member().meetupId() != null) {
                        ParticipantData participantData = toParticipantData(participant);
                        allParticipants.put(participant.member().meetupId(), participantData);
                    }
                }
                
                // Filter eligible participants for the raffle
                eligibleParticipantIds = participants.stream()
                    .filter(p -> p.member() != null && p.member().meetupId() != null)
                    .filter(p -> p.rsvpStatus() == ParticipantRecord.RsvpStatus.YES)
                    .filter(p -> !p.isOrganizer())
                    .filter(p -> !p.hasEnteredRaffle())
                    .filter(p -> p.attendanceStatus() != ParticipantRecord.AttendanceStatus.NO_SHOW)
                    .filter(p -> p.wonPrize() == null)
                    .map(p -> p.member().meetupId())
                    .collect(Collectors.toList());
            }
        }
        
        return new RaffleDataViewData(
            input.eventId(),
            eventDraft.title(),
            availablePrizes,
            allParticipants,
            eligibleParticipantIds
        );
    }
    
    private PrizeData toPrizeData(PrizeRecord prize) {
        return new PrizeData(
            prize.id(),
            prize.name(),
            prize.description(),
            prize.voucherCode()
        );
    }
    
    private ParticipantData toParticipantData(ParticipantRecord participant) {
        return new ParticipantData(
            participant.id(),
            participant.member() != null ? participant.member().meetupId() : null,
            participant.member() != null ? participant.member().name() : "Unknown",
            participant.hasEnteredRaffle(),
            participant.isOrganizer(),
            participant.rsvpStatus() != null ? participant.rsvpStatus().name() : null,
            participant.attendanceStatus() != null ? participant.attendanceStatus().name() : null,
            participant.wonPrize() != null
        );
    }
}