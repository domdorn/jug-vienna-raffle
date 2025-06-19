package com.dominikdorn.javavienna.portal.adapter.out.persistence.repository;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Member;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Participant;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Participant.AttendanceStatus;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Participant.RSVPStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    /**
     * Find a participant by event and member
     */
    Optional<Participant> findByEventAndMember(Event event, Member member);

    /**
     * Find all participants for a specific event
     */
    List<Participant> findByEvent(Event event);

    /**
     * Find all participants for a specific event with a specific RSVP status
     */
    List<Participant> findByEventAndRsvpStatus(Event event, RSVPStatus rsvpStatus);

    /**
     * Find all participants for a specific event with a specific attendance status
     */
    List<Participant> findByEventAndAttendanceStatus(Event event, AttendanceStatus attendanceStatus);

    /**
     * Find all participants eligible for a raffle (RSVP=YES, not organizers, and attended)
     */
    List<Participant> findByEventAndRsvpStatusAndIsOrganizerAndAttendanceStatus(
            Event event,
            RSVPStatus rsvpStatus,
            Boolean isOrganizer,
            AttendanceStatus attendanceStatus);
    
    /**
     * Find all participants for a specific event by event ID
     */
    List<Participant> findByEventId(Long eventId);
    
    /**
     * Find all participants who are eligible for raffle by event ID
     */
    List<Participant> findByEventIdAndAttendanceStatusAndHasEnteredRaffle(
            Long eventId,
            String attendanceStatus,
            Boolean hasEnteredRaffle);
}