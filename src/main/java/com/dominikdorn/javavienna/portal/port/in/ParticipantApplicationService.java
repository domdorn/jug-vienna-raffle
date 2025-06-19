package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantFormRecord;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Application service for participant management operations
 */
public interface ParticipantApplicationService {
    
    /**
     * Get an event by its Meetup ID
     */
    Optional<EventRecord> getEventByMeetupId(String meetupId);

    /**
     * Get all events
     */
    List<EventRecord> getAllEvents();

    /**
     * Get all participants for an event
     */
    List<ParticipantRecord> getParticipantsForEvent(EventRecord event);

    /**
     * Get raffle-eligible participants for an event
     */
    List<ParticipantRecord> getRaffleEligibleParticipants(EventRecord event);

    /**
     * Import a Meetup event by ID
     */
    EventRecord importEvent(String meetupId);

    /**
     * Sync members for an event from external service to local database
     */
    int syncEventMembers(Long eventId);

    /**
     * Sync members for an event by Meetup ID
     */
    int syncEventMembersByMeetupId(String meetupId);

    /**
     * Mark a participant as having entered the raffle
     */
    ParticipantRecord markParticipantEnteredRaffle(Long participantId);

    /**
     * Mark a participant as attended and having entered the raffle
     */
    ParticipantRecord markParticipantAttendedAndEnteredRaffle(Long participantId);

    /**
     * Mark a participant as no-show and having entered the raffle
     */
    ParticipantRecord markParticipantNoShowAndEnteredRaffle(Long participantId);

    /**
     * Reset raffle entry status for all participants of an event
     */
    void resetRaffleEntryForEvent(EventRecord event);

    // ===== Form Record methods for UI layer =====

    /**
     * Get an event form record by ID
     */
    Optional<EventFormRecord> getEventFormById(Long id);

    /**
     * Get all events as form records
     */
    List<EventFormRecord> getAllEventForms();

    /**
     * Save an event form
     */
    EventFormRecord saveEventForm(EventFormRecord eventForm);

    /**
     * Get participants for an event as form records
     */
    List<ParticipantFormRecord> getParticipantFormsForEvent(Long eventId);

    /**
     * Get a participant form record by ID
     */
    Optional<ParticipantFormRecord> getParticipantFormById(Long id);

    /**
     * Update participant raffle status
     */
    ParticipantFormRecord updateParticipantRaffleStatus(Long participantId, boolean hasEnteredRaffle);

    /**
     * Update participant attendance status
     */
    ParticipantFormRecord updateParticipantAttendanceStatus(Long participantId, String attendanceStatus);

    /**
     * Import participants from CSV data
     */
    int importParticipantsFromCsv(EventRecord event, List<Map<String, String>> csvData, 
        String idColumn, String nameColumn, String emailColumn, boolean skipDuplicates);
}