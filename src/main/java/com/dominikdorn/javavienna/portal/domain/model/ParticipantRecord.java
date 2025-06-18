package com.dominikdorn.javavienna.portal.domain.model;

/**
 * Immutable domain object representing a participant
 */
public record ParticipantRecord(
    Long id,
    MemberRecord member,
    EventRecord event,
    String rsvpId,
    boolean isOrganizer,
    boolean hasEnteredRaffle,
    RsvpStatus rsvpStatus,
    AttendanceStatus attendanceStatus,
    PrizeRecord wonPrize,
    ParticipantSource source
) {
    /**
     * Enum representing RSVP status (simplified to YES/NO)
     */
    public enum RsvpStatus {
        YES,    // Confirmed attendance
        NO      // Declined attendance
    }

    /**
     * Enum representing attendance status
     */
    public enum AttendanceStatus {
        UNKNOWN,    // Attendance status is unknown
        ATTENDED,   // Member attended the event
        NO_SHOW     // Member did not show up
    }

    /**
     * Enum representing the source of the participant data
     */
    public enum ParticipantSource {
        MEETUP,     // Participant imported from Meetup
        CSV,        // Participant imported from CSV
        BOTH        // Participant found in both Meetup and CSV sources
    }

    /**
     * Create a participant with updated attendance status
     */
    public ParticipantRecord withAttendanceStatus(AttendanceStatus newStatus) {
        return new ParticipantRecord(
            this.id,
            this.member,
            this.event,
            this.rsvpId,
            this.isOrganizer,
            this.hasEnteredRaffle,
            this.rsvpStatus,
            newStatus,
            this.wonPrize,
            this.source
        );
    }

    /**
     * Create a participant marked as entered in raffle
     */
    public ParticipantRecord withEnteredRaffle() {
        return new ParticipantRecord(
            this.id,
            this.member,
            this.event,
            this.rsvpId,
            this.isOrganizer,
            true, // Has entered raffle
            this.rsvpStatus,
            this.attendanceStatus,
            this.wonPrize,
            this.source
        );
    }

    /**
     * Create a participant with updated source
     */
    public ParticipantRecord withSource(ParticipantSource newSource) {
        return new ParticipantRecord(
            this.id,
            this.member,
            this.event,
            this.rsvpId,
            this.isOrganizer,
            this.hasEnteredRaffle,
            this.rsvpStatus,
            this.attendanceStatus,
            this.wonPrize,
            newSource
        );
    }
}