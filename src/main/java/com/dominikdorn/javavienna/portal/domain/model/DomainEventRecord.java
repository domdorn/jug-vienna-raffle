package com.dominikdorn.javavienna.portal.domain.model;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Represents a domain event that occurred in the system.
 * This is used for audit logging and tracking all actions.
 */
public record DomainEventRecord(
    Long id,
    String eventType,
    String aggregateType,
    String aggregateId,
    Map<String, Object> eventData,
    Map<String, Object> metadata,
    String userId,
    OffsetDateTime occurredAt
) {
    
    // Common event types
    public static class EventTypes {
        // Speaker events
        public static final String SPEAKER_CREATED = "SpeakerCreated";
        public static final String SPEAKER_UPDATED = "SpeakerUpdated";
        public static final String SPEAKER_DELETED = "SpeakerDeleted";
        public static final String SPEAKER_ACTIVATED = "SpeakerActivated";
        public static final String SPEAKER_DEACTIVATED = "SpeakerDeactivated";
        public static final String SPEAKER_IMAGE_UPDATED = "SpeakerImageUpdated";
        
        // Company events
        public static final String COMPANY_CREATED = "CompanyCreated";
        public static final String COMPANY_UPDATED = "CompanyUpdated";
        public static final String COMPANY_DELETED = "CompanyDeleted";
        public static final String SPEAKER_ASSIGNED_TO_COMPANY = "SpeakerAssignedToCompany";
        public static final String SPEAKER_REMOVED_FROM_COMPANY = "SpeakerRemovedFromCompany";
        
        // Talk events
        public static final String TALK_CREATED = "TalkCreated";
        public static final String TALK_UPDATED = "TalkUpdated";
        public static final String TALK_DELETED = "TalkDeleted";
        public static final String TALK_SPEAKERS_ASSIGNED = "TalkSpeakersAssigned";
        public static final String TALK_RESOURCE_ADDED = "TalkResourceAdded";
        public static final String TALK_RESOURCE_REMOVED = "TalkResourceRemoved";
        public static final String TALK_REORDERED = "TalkReordered";
        
        // Event events (meetup events)
        public static final String EVENT_CREATED = "EventCreated";
        public static final String EVENT_UPDATED = "EventUpdated";
        public static final String EVENT_PUBLISHED = "EventPublished";
        public static final String EVENT_CANCELLED = "EventCancelled";
        public static final String EVENT_COMPLETED = "EventCompleted";
        public static final String EVENT_SYNCED_FROM_MEETUP = "EventSyncedFromMeetup";
        
        // Prize events
        public static final String PRIZE_CREATED = "PrizeCreated";
        public static final String PRIZE_UPDATED = "PrizeUpdated";
        public static final String PRIZE_DELETED = "PrizeDeleted";
        public static final String RAFFLE_EXECUTED = "RaffleExecuted";
        public static final String PRIZE_WINNER_SELECTED = "PrizeWinnerSelected";
        
        // Sponsorship events
        public static final String SPONSORSHIP_CREATED = "SponsorshipCreated";
        public static final String SPONSORSHIP_UPDATED = "SponsorshipUpdated";
        public static final String SPONSORSHIP_ENDED = "SponsorshipEnded";
        public static final String SPONSORSHIP_RENEWED = "SponsorshipRenewed";
        
        // Member events
        public static final String MEMBER_CREATED = "MemberCreated";
        public static final String MEMBER_UPDATED = "MemberUpdated";
        public static final String MEMBER_STATUS_CHANGED = "MemberStatusChanged";
        public static final String MEMBER_SYNCED_FROM_MEETUP = "MemberSyncedFromMeetup";
        
        // Location events
        public static final String LOCATION_CREATED = "LocationCreated";
        public static final String LOCATION_UPDATED = "LocationUpdated";
        public static final String LOCATION_SET_AS_DEFAULT = "LocationSetAsDefault";
        public static final String LOCATION_DELETED = "LocationDeleted";
    }
    
    // Common aggregate types
    public static class AggregateTypes {
        public static final String SPEAKER = "Speaker";
        public static final String COMPANY = "Company";
        public static final String TALK = "Talk";
        public static final String EVENT = "Event";
        public static final String PRIZE = "Prize";
        public static final String SPONSORSHIP = "Sponsorship";
        public static final String MEMBER = "Member";
        public static final String LOCATION = "Location";
        public static final String RAFFLE = "Raffle";
    }
    
    // Factory methods for common events
    public static DomainEventRecord speakerCreated(Long speakerId, Map<String, Object> speakerData, String userId) {
        return new DomainEventRecord(
            null,
            EventTypes.SPEAKER_CREATED,
            AggregateTypes.SPEAKER,
            speakerId.toString(),
            speakerData,
            null,
            userId,
            OffsetDateTime.now()
        );
    }
    
    public static DomainEventRecord speakerUpdated(Long speakerId, Map<String, Object> changes, String userId) {
        return new DomainEventRecord(
            null,
            EventTypes.SPEAKER_UPDATED,
            AggregateTypes.SPEAKER,
            speakerId.toString(),
            changes,
            null,
            userId,
            OffsetDateTime.now()
        );
    }
    
    public static DomainEventRecord talkCreated(Long talkId, Long eventId, Map<String, Object> talkData, String userId) {
        Map<String, Object> eventData = new java.util.HashMap<>(talkData);
        eventData.put("eventId", eventId);
        return new DomainEventRecord(
            null,
            EventTypes.TALK_CREATED,
            AggregateTypes.TALK,
            talkId.toString(),
            eventData,
            null,
            userId,
            OffsetDateTime.now()
        );
    }
    
    public static DomainEventRecord eventPublished(Long eventId, Map<String, Object> eventData, String userId) {
        return new DomainEventRecord(
            null,
            EventTypes.EVENT_PUBLISHED,
            AggregateTypes.EVENT,
            eventId.toString(),
            eventData,
            null,
            userId,
            OffsetDateTime.now()
        );
    }
    
    public static DomainEventRecord companyCreated(Long companyId, Map<String, Object> companyData, String userId) {
        return new DomainEventRecord(
            null,
            EventTypes.COMPANY_CREATED,
            AggregateTypes.COMPANY,
            companyId.toString(),
            companyData,
            null,
            userId,
            OffsetDateTime.now()
        );
    }
}