package com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Member;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Participant;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Participant.AttendanceStatus;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Participant.RSVPStatus;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.EventRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.MemberRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.ParticipantRepository;
import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Adapter implementation of the MeetupPort interface
 * This adapter handles all Meetup-related persistence operations
 */
@Component
@RequiredArgsConstructor
public class MeetupPersistenceAdapter implements MeetupPort {

    private final EventRepository eventRepository;
    private final ParticipantRepository participantRepository;
    private final MemberRepository memberRepository;
    private final MeetupClientPort meetupClientPort;

    @Override
    @Transactional(readOnly = true)
    public Optional<EventRecord> getEventByMeetupId(String meetupId) {
        return eventRepository.findByMeetupId(meetupId)
                .map(EntityToDomainMapper::toEventRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventRecord> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(EntityToDomainMapper::toEventRecord)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParticipantRecord> getParticipantsForEvent(EventRecord event) {
        return eventRepository.findById(event.id())
                .map(participantRepository::findByEvent)
                .orElse(List.of())
                .stream()
                .map(EntityToDomainMapper::toParticipantRecord)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParticipantRecord> getRaffleEligibleParticipants(EventRecord event) {
        return eventRepository.findById(event.id())
                .map(eventEntity -> participantRepository.findByEventAndRsvpStatusAndIsOrganizerAndAttendanceStatus(
                        eventEntity,
                        RSVPStatus.YES,
                        false,
                        AttendanceStatus.ATTENDED
                ))
                .orElse(List.of())
                .stream()
                .filter(Participant::getHasEnteredRaffle)
                .map(EntityToDomainMapper::toParticipantRecord)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EventRecord importEvent(String meetupId) {
        // Fetch event from Meetup API
        return meetupClientPort.getEvent(meetupId)
                .map(event -> {
                    // Check if event already exists
                    Optional<Event> existing = eventRepository.findByMeetupId(meetupId);
                    Event entity = existing.orElse(new Event());
                    
                    // Update entity with data from Meetup
                    entity.setMeetupId(meetupId);
                    entity.setTitle(event.title());
                    entity.setDescription(event.description());
                    entity.setStartDateTime(event.eventDate());
                    entity.setVenueId(event.venue());
                    entity.setMeetupEventUrl(event.link());
                    
                    return EntityToDomainMapper.toEventRecord(eventRepository.save(entity));
                })
                .orElseThrow(() -> new IllegalArgumentException("Event not found on Meetup: " + meetupId));
    }

    @Override
    @Transactional
    public int syncEventMembers(Long eventId) {
        return eventRepository.findById(eventId)
                .map(event -> syncEventMembersByMeetupId(event.getMeetupId()))
                .orElse(0);
    }

    @Override
    @Transactional
    public int syncEventMembersByMeetupId(String meetupId) {
        // Fetch event with RSVPs from Meetup API
        return meetupClientPort.getEventWithRSVPs(meetupId)
                .map(eventWithRsvps -> {
                    // First ensure the event exists in our database
                    Event event = eventRepository.findByMeetupId(meetupId)
                            .orElseGet(() -> {
                                // Import the event first
                                importEvent(meetupId);
                                return eventRepository.findByMeetupId(meetupId)
                                        .orElseThrow(() -> new IllegalStateException("Failed to import event"));
                            });
                    
                    int syncedCount = 0;
                    // Process RSVPs
                    for (var rsvp : eventWithRsvps.members()) {
                        // Find or create member
                        Member member = memberRepository.findByMeetupId(rsvp.id())
                                .orElseGet(() -> {
                                    Member newMember = new Member();
                                    newMember.setMeetupId(rsvp.id());
                                    newMember.setName(rsvp.name());
                                    newMember.setEmail(rsvp.email());
                                    return memberRepository.save(newMember);
                                });
                        
                        // Find or create participant
                        participantRepository.findByEventAndMember(event, member)
                                .orElseGet(() -> {
                                    Participant participant = new Participant();
                                    participant.setEvent(event);
                                    participant.setMember(member);
                                    participant.setRsvpStatus(RSVPStatus.YES); // Default to YES for RSVPs
                                    participant.setAttendanceStatus(AttendanceStatus.UNKNOWN);
                                    participant.setIsOrganizer(rsvp.isOrganizer() != null ? rsvp.isOrganizer() : false);
                                    participant.setHasEnteredRaffle(false);
                                    participantRepository.save(participant);
                                    return participant;
                                });
                        syncedCount++;
                    }
                    return syncedCount;
                })
                .orElse(0);
    }

    @Override
    @Transactional
    public ParticipantRecord markParticipantEnteredRaffle(Long participantId) {
        return participantRepository.findById(participantId)
                .map(participant -> {
                    participant.setHasEnteredRaffle(true);
                    return EntityToDomainMapper.toParticipantRecord(participantRepository.save(participant));
                })
                .orElseThrow(() -> new IllegalArgumentException("Participant not found: " + participantId));
    }

    @Override
    @Transactional
    public ParticipantRecord markParticipantAttendedAndEnteredRaffle(Long participantId) {
        return participantRepository.findById(participantId)
                .map(participant -> {
                    participant.setAttendanceStatus(AttendanceStatus.ATTENDED);
                    participant.setHasEnteredRaffle(true);
                    return EntityToDomainMapper.toParticipantRecord(participantRepository.save(participant));
                })
                .orElseThrow(() -> new IllegalArgumentException("Participant not found: " + participantId));
    }

    @Override
    @Transactional
    public ParticipantRecord markParticipantNoShowAndEnteredRaffle(Long participantId) {
        return participantRepository.findById(participantId)
                .map(participant -> {
                    participant.setAttendanceStatus(AttendanceStatus.NO_SHOW);
                    participant.setHasEnteredRaffle(true);
                    return EntityToDomainMapper.toParticipantRecord(participantRepository.save(participant));
                })
                .orElseThrow(() -> new IllegalArgumentException("Participant not found: " + participantId));
    }

    @Override
    @Transactional
    public void resetRaffleEntryForEvent(EventRecord event) {
        eventRepository.findById(event.id())
                .map(participantRepository::findByEvent)
                .orElse(List.of())
                .forEach(participant -> {
                    participant.setHasEnteredRaffle(false);
                    participantRepository.save(participant);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EventRecord> getEventById(Long id) {
        return eventRepository.findById(id)
                .map(EntityToDomainMapper::toEventRecord);
    }

    @Override
    @Transactional
    public EventRecord saveEvent(EventRecord event) {
        Event entity = eventRepository.findById(event.id())
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + event.id()));
        
        // Update entity fields from record
        entity.setTitle(event.title());
        entity.setDescription(event.description());
        entity.setStartDateTime(event.eventDate());
        // EventRecord doesn't have endDateTime, set a default duration if needed
        // Add more field mappings as needed
        
        return EntityToDomainMapper.toEventRecord(eventRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ParticipantRecord> getParticipantById(Long id) {
        return participantRepository.findById(id)
                .map(EntityToDomainMapper::toParticipantRecord);
    }

    @Override
    @Transactional
    public ParticipantRecord markParticipantNotEnteredRaffle(Long participantId) {
        return participantRepository.findById(participantId)
                .map(participant -> {
                    participant.setHasEnteredRaffle(false);
                    return EntityToDomainMapper.toParticipantRecord(participantRepository.save(participant));
                })
                .orElseThrow(() -> new IllegalArgumentException("Participant not found: " + participantId));
    }

    @Override
    @Transactional
    public ParticipantRecord markParticipantAttended(Long participantId) {
        return participantRepository.findById(participantId)
                .map(participant -> {
                    participant.setAttendanceStatus(AttendanceStatus.ATTENDED);
                    return EntityToDomainMapper.toParticipantRecord(participantRepository.save(participant));
                })
                .orElseThrow(() -> new IllegalArgumentException("Participant not found: " + participantId));
    }

    @Override
    @Transactional
    public ParticipantRecord markParticipantNoShow(Long participantId) {
        return participantRepository.findById(participantId)
                .map(participant -> {
                    participant.setAttendanceStatus(AttendanceStatus.NO_SHOW);
                    return EntityToDomainMapper.toParticipantRecord(participantRepository.save(participant));
                })
                .orElseThrow(() -> new IllegalArgumentException("Participant not found: " + participantId));
    }

    @Override
    @Transactional
    public ParticipantRecord resetParticipantAttendanceStatus(Long participantId) {
        return participantRepository.findById(participantId)
                .map(participant -> {
                    participant.setAttendanceStatus(AttendanceStatus.UNKNOWN);
                    return EntityToDomainMapper.toParticipantRecord(participantRepository.save(participant));
                })
                .orElseThrow(() -> new IllegalArgumentException("Participant not found: " + participantId));
    }

    @Override
    @Transactional
    public int importParticipantsFromCsv(EventRecord event, List<Map<String, String>> csvData,
                                         String idColumn, String nameColumn, String emailColumn, boolean skipDuplicates) {
        Event eventEntity = eventRepository.findById(event.id())
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + event.id()));
        
        int imported = 0;
        for (Map<String, String> row : csvData) {
            String email = row.get(emailColumn);
            String name = row.get(nameColumn);
            String id = row.get(idColumn);
            
            if (email == null || email.trim().isEmpty()) {
                continue;
            }
            
            // Find or create member
            // Try to find member by email or meetup ID
            Optional<Member> existingMember = Optional.empty();
            if (id != null && !id.trim().isEmpty()) {
                existingMember = memberRepository.findByMeetupId(id);
            }
            
            Member member = existingMember
                    .orElseGet(() -> {
                        Member newMember = new Member();
                        newMember.setEmail(email);
                        newMember.setName(name != null ? name : email);
                        newMember.setMeetupId(id);
                        return memberRepository.save(newMember);
                    });
            
            // Check if participant already exists
            Optional<Participant> existing = participantRepository.findByEventAndMember(eventEntity, member);
            if (existing.isPresent() && skipDuplicates) {
                continue;
            }
            
            // Create or update participant
            Participant participant = existing.orElse(new Participant());
            participant.setEvent(eventEntity);
            participant.setMember(member);
            participant.setRsvpStatus(RSVPStatus.YES);
            participant.setAttendanceStatus(AttendanceStatus.UNKNOWN);
            participant.setIsOrganizer(false);
            participant.setHasEnteredRaffle(false);
            
            participantRepository.save(participant);
            imported++;
        }
        
        return imported;
    }
}