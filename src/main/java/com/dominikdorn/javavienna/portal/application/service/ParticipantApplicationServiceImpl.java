package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.*;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.port.in.ParticipantApplicationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Application service for participant management
 * This service acts as a façade between the UI layer and the domain layer
 */
@Service
@Transactional(readOnly = true)
public class ParticipantApplicationServiceImpl implements ParticipantApplicationService {

    private final MeetupPort meetupPort;

    public ParticipantApplicationServiceImpl(MeetupPort meetupPort) {
        this.meetupPort = meetupPort;
    }

    /**
     * Get an event by its Meetup ID
     */
    @Override
    public Optional<EventRecord> getEventByMeetupId(String meetupId) {
        return meetupPort.getEventByMeetupId(meetupId);
    }

    /**
     * Get all events
     */
    @Override
    public List<EventRecord> getAllEvents() {
        return meetupPort.getAllEvents();
    }

    /**
     * Get all participants for an event
     */
    @Override
    public List<ParticipantRecord> getParticipantsForEvent(EventRecord event) {
        return meetupPort.getParticipantsForEvent(event);
    }

    /**
     * Get raffle-eligible participants for an event
     */
    @Override
    public List<ParticipantRecord> getRaffleEligibleParticipants(EventRecord event) {
        return meetupPort.getRaffleEligibleParticipants(event);
    }

    /**
     * Import a Meetup event by ID
     * This will fetch event data from external service and store it locally
     */
    @Override
    @Transactional
    public EventRecord importEvent(String meetupId) {
        return meetupPort.importEvent(meetupId);
    }

    /**
     * Sync members for an event from external service to local database
     */
    @Override
    @Transactional
    public int syncEventMembers(Long eventId) {
        return meetupPort.syncEventMembers(eventId);
    }

    /**
     * Sync members for an event by Meetup ID
     */
    @Override
    @Transactional
    public int syncEventMembersByMeetupId(String meetupId) {
        return meetupPort.syncEventMembersByMeetupId(meetupId);
    }

    /**
     * Mark a participant as having entered the raffle
     */
    @Override
    @Transactional
    public ParticipantRecord markParticipantEnteredRaffle(Long participantId) {
        return meetupPort.markParticipantEnteredRaffle(participantId);
    }

    /**
     * Mark a participant as attended and having entered the raffle
     */
    @Override
    @Transactional
    public ParticipantRecord markParticipantAttendedAndEnteredRaffle(Long participantId) {
        return meetupPort.markParticipantAttendedAndEnteredRaffle(participantId);
    }

    /**
     * Mark a participant as no-show and having entered the raffle
     */
    @Override
    @Transactional
    public ParticipantRecord markParticipantNoShowAndEnteredRaffle(Long participantId) {
        return meetupPort.markParticipantNoShowAndEnteredRaffle(participantId);
    }

    /**
     * Reset raffle entry status for all participants of an event
     */
    @Override
    @Transactional
    public void resetRaffleEntryForEvent(EventRecord event) {
        meetupPort.resetRaffleEntryForEvent(event);
    }

    // ===== Form Record methods for UI layer =====

    /**
     * Get an event form record by ID
     */
    @Override
    public Optional<EventFormRecord> getEventFormById(Long id) {
        return meetupPort.getEventById(id)
                .map(EventFormRecord::fromEventRecord);
    }

    /**
     * Get a participant form record by ID
     */
    @Override
    public Optional<ParticipantFormRecord> getParticipantFormById(Long id) {
        return meetupPort.getParticipantById(id)
                .map(ParticipantFormRecord::fromParticipantRecord);
    }

    /**
     * Update participant raffle status
     */
    @Override
    @Transactional
    public ParticipantFormRecord updateParticipantRaffleStatus(Long participantId,
        boolean hasEnteredRaffle) {
        ParticipantRecord updatedParticipant = hasEnteredRaffle ?
                meetupPort.markParticipantEnteredRaffle(participantId) :
                meetupPort.markParticipantNotEnteredRaffle(participantId);
        return ParticipantFormRecord.fromParticipantRecord(updatedParticipant);
    }

}