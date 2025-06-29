package com.dominikdorn.javavienna.portal.adapter.out.persistence.jdbi;

import com.dominikdorn.javavienna.portal.domain.model.*;
import com.dominikdorn.javavienna.portal.domain.model.EventRecordWithRSVPs;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import org.jdbi.v3.core.Jdbi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class MeetupJdbiAdapter implements MeetupPort {
    
    private static final Logger log = LoggerFactory.getLogger(MeetupJdbiAdapter.class);
    private final Jdbi jdbi;
    private final MeetupClientPort meetupClientPort;
    private final EventDraftJdbiAdapter eventAdapter;
    private final MemberJdbiAdapter memberAdapter;
    private final ParticipantJdbiAdapter participantAdapter;
    
    public MeetupJdbiAdapter(Jdbi jdbi, MeetupClientPort meetupClientPort,
                           EventDraftJdbiAdapter eventAdapter,
                           MemberJdbiAdapter memberAdapter,
                           ParticipantJdbiAdapter participantAdapter) {
        this.jdbi = jdbi;
        this.meetupClientPort = meetupClientPort;
        this.eventAdapter = eventAdapter;
        this.memberAdapter = memberAdapter;
        this.participantAdapter = participantAdapter;
    }
    
    @Override
    public Optional<EventRecord> getEventByMeetupId(String meetupId) {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, meetup_id, start_date_time
                FROM event
                WHERE meetup_id = :meetupId
                """)
                .bind("meetupId", meetupId)
                .map((rs, ctx) -> EventRecord.simple(
                    rs.getLong("id"),
                    rs.getString("meetup_id"),
                    rs.getString("title")
                ))
                .findOne()
        );
    }
    
    @Override
    public List<EventRecord> getAllEvents() {
        return jdbi.withHandle(handle ->
            handle.createQuery("""
                SELECT id, title, meetup_id, start_date_time
                FROM event
                ORDER BY start_date_time DESC
                """)
                .map((rs, ctx) -> EventRecord.simple(
                    rs.getLong("id"),
                    rs.getString("meetup_id"),
                    rs.getString("title")
                ))
                .list()
        );
    }
    
    @Override
    public List<ParticipantRecord> getParticipantsForEvent(EventRecord event) {
        return participantAdapter.findByEventId(event.id());
    }
    
    @Override
    public List<ParticipantRecord> getRaffleEligibleParticipants(EventRecord event) {
        return participantAdapter.findRaffleEligibleByEventId(event.id());
    }
    
    @Override
    @Transactional
    public EventRecord importEvent(String meetupId) {
        log.info("Importing event from Meetup with ID: {}", meetupId);
        
        // Fetch event from external service
        Optional<EventRecord> eventOpt = meetupClientPort.getEvent(meetupId);
        if (eventOpt.isEmpty()) {
            throw new IllegalArgumentException("Event not found on Meetup: " + meetupId);
        }
        EventRecord externalEvent = eventOpt.get();
        
        // Check if event already exists
        Optional<EventRecord> existing = getEventByMeetupId(meetupId);
        if (existing.isPresent()) {
            log.info("Event already exists with Meetup ID: {}", meetupId);
            return existing.get();
        }
        
        // Create new event draft
        EventDraftRecord empty = EventDraftRecord.empty();
        EventDraftRecord eventDraft = new EventDraftRecord(
            null, // id
            externalEvent.title(),
            externalEvent.description(),
            externalEvent.eventDate(),
            empty.duration(), // default duration
            externalEvent.venue(),
            null, // howToFindUs not available
            null, // latitude
            null, // longitude
            EventDraftRecord.EventDraftStatus.PUBLISHED,
            "PUBLISHED", // publishStatus
            null, // question
            true, // selfRsvp
            null, // featuredPhotoId
            empty.eventHosts(),
            empty.topics(),
            empty.attributes(),
            null, // speakerName
            null, // speakerBio
            null, // speakerCompany
            false, // isPaidEvent
            null, // feeAmount
            "EUR", // feeCurrency
            null, // feeDescription
            null, // rsvpOpenTime
            null, // rsvpCloseTime
            null, // guestLimit
            false, // allowGuests
            OffsetDateTime.now(), // createdAt
            OffsetDateTime.now(), // updatedAt
            meetupId, // meetupEventId - set to same as meetupId for imported events
            "https://www.meetup.com/java-vienna/events/" + meetupId, // meetupEventUrl
            meetupId, // meetupId
            EventDraftRecord.SyncStatus.SYNCED,
            OffsetDateTime.now(), // lastSyncedAt
            null, // token
            false, // prizesEnabled
            null, // raffleExecutedAt
            empty.prizes(),
            empty.talks(),
            empty.participants()
        );
        
        EventDraftRecord savedDraft = eventAdapter.saveEventDraft(eventDraft);
        
        log.info("Successfully imported event with ID: {}", savedDraft.id());
        
        return EventRecord.simple(
            savedDraft.id(),
            savedDraft.meetupId(),
            savedDraft.title()
        );
    }
    
    @Override
    @Transactional
    public int syncEventMembers(Long eventId) {
        log.info("Syncing members for event ID: {}", eventId);
        
        // Get event
        Optional<EventDraftRecord> eventOpt = eventAdapter.getEventDraftById(eventId);
        if (eventOpt.isEmpty()) {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }
        
        EventDraftRecord event = eventOpt.get();
        if (event.meetupId() == null) {
            throw new IllegalStateException("Event has no Meetup ID: " + eventId);
        }
        
        return syncEventMembersByMeetupId(event.meetupId());
    }
    
    @Override
    @Transactional
    public int syncEventMembersByMeetupId(String meetupId) {
        log.info("Syncing members for Meetup event ID: {}", meetupId);
        
        // Get event
        Optional<EventRecord> eventOpt = getEventByMeetupId(meetupId);
        if (eventOpt.isEmpty()) {
            throw new IllegalArgumentException("Event not found with Meetup ID: " + meetupId);
        }
        EventRecord event = eventOpt.get();
        
        // Fetch RSVPs from external service
        Optional<EventRecordWithRSVPs> externalDataOpt = meetupClientPort.getEventWithRSVPs(meetupId);
        if (externalDataOpt.isEmpty()) {
            log.warn("No event with RSVPs found for Meetup ID: {}", meetupId);
            return 0;
        }
        EventRecordWithRSVPs externalData = externalDataOpt.get();
        
        int syncedCount = 0;
        
        for (EventRecordWithRSVPs.RSVPMember rsvp : externalData.members()) {
            // Create or update member
            MemberRecord member = memberAdapter.getMemberByMeetupId(rsvp.id())
                .map(existingMember -> {
                    // Update photo URL if it's different or was missing
                    if ((rsvp.photoUrl() != null && !rsvp.photoUrl().equals(existingMember.photoUrl())) ||
                        (existingMember.photoUrl() == null && rsvp.photoUrl() != null)) {
                        return memberAdapter.saveMember(new MemberRecord(
                            existingMember.id(),
                            existingMember.meetupId(),
                            rsvp.name(),
                            existingMember.email(),
                            rsvp.photoUrl(),
                            OffsetDateTime.now()
                        ));
                    }
                    return existingMember;
                })
                .orElseGet(() -> memberAdapter.saveMember(new MemberRecord(
                    null,
                    rsvp.id(),
                    rsvp.name(),
                    null, // email not provided by API
                    rsvp.photoUrl(),
                    OffsetDateTime.now()
                )));
            
            // Create or update participant
            ParticipantRecord participant = new ParticipantRecord(
                null,
                member,
                event,
                rsvp.rsvp_id(),
                rsvp.isOrganizer() != null ? rsvp.isOrganizer() : false,
                rsvp.hasEnteredRaffle() != null ? rsvp.hasEnteredRaffle() : false,
                ParticipantRecord.RsvpStatus.YES, // Default to YES for RSVPs
                ParticipantRecord.AttendanceStatus.UNKNOWN,
                null, // wonPrize
                ParticipantRecord.ParticipantSource.MEETUP
            );
            
            participantAdapter.save(participant);
            syncedCount++;
        }
        
        log.info("Successfully synced {} members for event", syncedCount);
        return syncedCount;
    }
    
    @Override
    public ParticipantRecord markParticipantEnteredRaffle(Long participantId) {
        return participantAdapter.markEnteredRaffle(participantId);
    }
    
    @Override
    public ParticipantRecord markParticipantAttendedAndEnteredRaffle(Long participantId) {
        return participantAdapter.markAttendedAndEnteredRaffle(participantId);
    }
    
    @Override
    public ParticipantRecord markParticipantNoShowAndEnteredRaffle(Long participantId) {
        return participantAdapter.markNoShowAndEnteredRaffle(participantId);
    }
    
    @Override
    public Optional<EventRecord> getEventById(Long id) {
        return eventAdapter.getEventDraftById(id)
            .map(draft -> EventRecord.simple(
                draft.id(),
                draft.meetupId(),
                draft.title()
            ));
    }
    
    @Override
    public Optional<ParticipantRecord> getParticipantById(Long id) {
        return participantAdapter.findById(id);
    }
    
    @Override
    public ParticipantRecord markParticipantNotEnteredRaffle(Long participantId) {
        return participantAdapter.markNotEnteredRaffle(participantId);
    }
    
    @Override
    public ParticipantRecord resetParticipantAttendanceStatus(Long participantId) {
        return participantAdapter.resetAttendanceStatus(participantId);
    }
    
    @Override
    @Transactional
    public int importParticipantsFromCsv(EventRecord event, List<Map<String, String>> csvData,
                                       String idColumn, String nameColumn, String emailColumn, 
                                       boolean skipDuplicates) {
        log.info("Importing {} participants from CSV for event {}", csvData.size(), event.id());
        
        int importedCount = 0;
        
        for (Map<String, String> row : csvData) {
            String memberId = row.get(idColumn);
            String name = row.get(nameColumn);
            String email = row.get(emailColumn);
            
            if (name == null || name.trim().isEmpty()) {
                log.warn("Skipping row with empty name");
                continue;
            }
            
            // Create or update member
            MemberRecord member = null;
            if (memberId != null && !memberId.trim().isEmpty()) {
                member = memberAdapter.getMemberByMeetupId(memberId).orElse(null);
            }
            
            if (member == null) {
                // Create new member
                member = memberAdapter.saveMember(new MemberRecord(
                    null,
                    memberId,
                    name,
                    email,
                    null, // photoUrl
                    OffsetDateTime.now()
                ));
            } else if (!skipDuplicates) {
                // Update existing member
                member = memberAdapter.saveMember(new MemberRecord(
                    member.id(),
                    member.meetupId(),
                    name,
                    email != null ? email : member.email(),
                    member.photoUrl(), // preserve existing photoUrl
                    OffsetDateTime.now()
                ));
            }
            
            // Create participant if not exists
            try {
                ParticipantRecord participant = new ParticipantRecord(
                    null,
                    member,
                    event,
                    null, // no RSVP ID for CSV imports
                    false, // isOrganizer
                    true, // hasEnteredRaffle - CSV imports are assumed to be attendees
                    ParticipantRecord.RsvpStatus.YES,
                    ParticipantRecord.AttendanceStatus.ATTENDED,
                    null, // wonPrize
                    ParticipantRecord.ParticipantSource.CSV
                );
                
                participantAdapter.save(participant);
                importedCount++;
            } catch (Exception e) {
                if (!skipDuplicates) {
                    throw e;
                }
                log.debug("Skipping duplicate participant: {}", name);
            }
        }
        
        log.info("Successfully imported {} participants from CSV", importedCount);
        return importedCount;
    }
}