package com.vaadin.demo.application.adapter;

import com.vaadin.demo.application.adapter.out.meetupclient.MeetupAPIClient.MeetupEventWithRSVPs;
import com.vaadin.demo.application.adapter.out.meetupclient.impl.MeetupEventWithRsvpWrapper;
import com.vaadin.demo.application.adapter.out.meetupclient.impl.MeetupEventWithRsvpWrapper.RSVPMember;
import com.vaadin.demo.application.adapter.out.persistence.data.Event;
import com.vaadin.demo.application.adapter.out.persistence.data.MeetupEvent;
import com.vaadin.demo.application.adapter.out.persistence.data.MeetupMember;
import com.vaadin.demo.application.adapter.out.persistence.data.Member;
import com.vaadin.demo.application.adapter.out.persistence.data.Participant;
import com.vaadin.demo.application.adapter.out.persistence.data.Prize;
import com.vaadin.demo.application.adapter.out.persistence.data.PrizeTemplate;
import com.vaadin.demo.application.adapter.out.persistence.data.Raffle;
import com.vaadin.demo.application.adapter.out.persistence.data.Speaker;
import com.vaadin.demo.application.adapter.out.persistence.data.Talk;
// Import Java class for API models
import com.vaadin.demo.application.domain.model.EventDraftRecord;
import com.vaadin.demo.application.domain.model.EventRecord;
import com.vaadin.demo.application.domain.model.EventRecordWithRSVPs;
import com.vaadin.demo.application.domain.model.MemberRecord;
import com.vaadin.demo.application.domain.model.ParticipantRecord;
import com.vaadin.demo.application.domain.model.ParticipantRecord.AttendanceStatus;
import com.vaadin.demo.application.domain.model.ParticipantRecord.RsvpStatus;
import com.vaadin.demo.application.domain.model.PrizeRecord;
import com.vaadin.demo.application.domain.model.PrizeTemplateRecord;
import com.vaadin.demo.application.domain.model.RaffleRecord;
import com.vaadin.demo.application.domain.model.SpeakerRecord;
import com.vaadin.demo.application.domain.model.TalkRecord;
import com.vaadin.demo.application.adapter.out.meetupclient.MeetupAPIClient;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper utility class to convert between JPA entities and domain records
 */
public class Mapper {

  /**
   * Convert from API MeetupEvent to domain EventRecord
   */
  public static EventRecord toEventRecord(MeetupAPIClient.MeetupEvent apiEvent) {
      if (apiEvent == null) {
          return null;
      }

    return new EventRecord(
        null, // No ID since this is coming from API
        apiEvent.id(),
        apiEvent.title(),
        apiEvent.description(),
        apiEvent.dateTime(),
        null, // No venue in API model
        apiEvent.eventUrl()
    );
  }

  /**
   * Convert JPA Member to domain MemberRecord
   */
  public static MemberRecord toMemberRecord(Member entity) {
      if (entity == null) {
          return null;
      }

    return new MemberRecord(
        entity.getId(),
        entity.getMeetupId(),
        entity.getName(),
        entity.getEmail(),
        entity.getLastUpdated()
    );
  }

  /**
   * Convert JPA MeetupEvent to domain EventRecord
   */
  public static EventRecord toEventRecord(MeetupEvent entity) {
      if (entity == null) {
          return null;
      }

    return new EventRecord(
        entity.getId(),
        entity.getMeetupId(),
        entity.getTitle(),
        entity.getDescription(),
        entity.getDateTime(),
        null, // venue is not in the entity
        entity.getEventUrl()
    );
  }

  /**
   * Convert JPA Participant to domain ParticipantRecord
   */
  public static ParticipantRecord toParticipantRecord(Participant entity) {
      if (entity == null) {
          return null;
      }

    return new ParticipantRecord(
        entity.getId(),
        toMemberRecord(entity.getMember()),
        toEventRecord(entity.getEvent()),
        entity.getRsvpId(),
        Boolean.TRUE.equals(entity.getIsOrganizer()),
        Boolean.TRUE.equals(entity.getHasEnteredRaffle()),
        fromJpaRsvpStatus(entity.getRsvpStatus()),
        fromJpaAttendanceStatus(entity.getAttendanceStatus()),
        toPrizeRecordWithoutWinner(entity.getWonPrize()),
        fromJpaParticipantSource(entity.getSource())
    );
  }

  /**
   * Convert JPA Prize to domain PrizeRecord
   */
  public static PrizeRecord toPrizeRecord(Prize entity) {
      if (entity == null) {
          return null;
      }

    return new PrizeRecord(
        entity.getId(),
        entity.getName(),
        entity.getDescription(),
        entity.getTemplateText(),
        toParticipantRecord(entity.getWinner()),
        null, // TODO: Remove raffle dependency
        entity.getVoucherCode(),
        entity.getValidUntil()
    );
  }

  /**
   * Convert JPA Prize to domain PrizeRecord without winner details (to avoid circular dependency)
   */
  public static PrizeRecord toPrizeRecordWithoutWinner(Prize entity) {
      if (entity == null) {
          return null;
      }

    return new PrizeRecord(
        entity.getId(),
        entity.getName(),
        entity.getDescription(),
        entity.getTemplateText(),
        null, // No winner to avoid circular dependency
        null, // TODO: Remove raffle dependency
        entity.getVoucherCode(),
        entity.getValidUntil()
    );
  }

  /**
   * Convert JPA PrizeTemplate to domain PrizeTemplateRecord
   */
  public static PrizeTemplateRecord toPrizeTemplateRecord(PrizeTemplate entity) {
      if (entity == null) {
          return null;
      }

    return new PrizeTemplateRecord(
        entity.getId(),
        entity.getName(),
        entity.getDescription(),
        entity.getTemplateText(),
        entity.getVoucherCode(),
        entity.getValidUntil()
    );
  }

  /**
   * Convert JPA Raffle to domain RaffleRecord
   *
   * @param includePrizes whether to include the prizes (to avoid recursion)
   */
  public static RaffleRecord toRaffleRecord(Raffle entity, boolean includePrizes) {
      if (entity == null) {
          return null;
      }

    List<PrizeRecord> prizes = includePrizes && entity.getPrizes() != null ?
        entity.getPrizes().stream()
            .map(Mapper::toPrizeRecord)
            .collect(Collectors.toList()) :
        List.of();

    return new RaffleRecord(
        entity.getId(),
        toEventRecord(entity.getEvent()),
        entity.getMeetup_event_id(),
        prizes
    );
  }

  /**
   * Convert JPA Raffle to domain RaffleRecord including prizes
   */
  public static RaffleRecord toRaffleRecord(Raffle entity) {
    return toRaffleRecord(entity, true);
  }

  /**
   * Convert JPA AttendanceStatus to domain model AttendanceStatus
   */
  public static AttendanceStatus fromJpaAttendanceStatus(Participant.AttendanceStatus status) {
      if (status == null) {
          return AttendanceStatus.UNKNOWN;
      }

    return switch (status) {
      case ATTENDED -> AttendanceStatus.ATTENDED;
      case NO_SHOW -> AttendanceStatus.NO_SHOW;
      case UNKNOWN -> AttendanceStatus.UNKNOWN;
    };
  }

  /**
   * Convert domain model AttendanceStatus to JPA AttendanceStatus
   */
  public static Participant.AttendanceStatus toJpaAttendanceStatus(AttendanceStatus status) {
      if (status == null) {
          return Participant.AttendanceStatus.UNKNOWN;
      }

    return switch (status) {
      case ATTENDED -> Participant.AttendanceStatus.ATTENDED;
      case NO_SHOW -> Participant.AttendanceStatus.NO_SHOW;
      case UNKNOWN -> Participant.AttendanceStatus.UNKNOWN;
    };
  }

  /**
   * Convert JPA RsvpStatus to domain model RsvpStatus
   */
  public static RsvpStatus fromJpaRsvpStatus(Participant.RSVPStatus status) {
      if (status == null) {
          return RsvpStatus.NO;
      }

    return switch (status) {
      case YES -> RsvpStatus.YES;
      case NO -> RsvpStatus.NO;
    };
  }

  /**
   * Convert domain model RsvpStatus to JPA RsvpStatus
   */
  public static Participant.RSVPStatus toJpaRsvpStatus(RsvpStatus status) {
      if (status == null) {
          return Participant.RSVPStatus.NO;
      }

    return switch (status) {
      case YES -> Participant.RSVPStatus.YES;
      case NO -> Participant.RSVPStatus.NO;
    };
  }

  /**
   * Convert JPA ParticipantSource to domain ParticipantSource
   */
  public static ParticipantRecord.ParticipantSource fromJpaParticipantSource(Participant.ParticipantSource source) {
      if (source == null) {
          return ParticipantRecord.ParticipantSource.MEETUP; // Default to MEETUP
      }

    return switch (source) {
      case MEETUP -> ParticipantRecord.ParticipantSource.MEETUP;
      case CSV -> ParticipantRecord.ParticipantSource.CSV;
      case BOTH -> ParticipantRecord.ParticipantSource.BOTH;
    };
  }

  /**
   * Convert domain ParticipantSource to JPA ParticipantSource
   */
  public static Participant.ParticipantSource toJpaParticipantSource(ParticipantRecord.ParticipantSource source) {
      if (source == null) {
          return Participant.ParticipantSource.MEETUP; // Default to MEETUP
      }

    return switch (source) {
      case MEETUP -> Participant.ParticipantSource.MEETUP;
      case CSV -> Participant.ParticipantSource.CSV;
      case BOTH -> Participant.ParticipantSource.BOTH;
    };
  }

  /**
   * Updates the member data from a Meetup API response
   */
  public static void updateFromApiResponse(MeetupMember meetupMember,
      MeetupAPIClient.Member apiMember) {
    meetupMember.setMeetupId(apiMember.id());
    meetupMember.setName(apiMember.name());
    meetupMember.setEmail(apiMember.email());
    meetupMember.setRsvpId(apiMember.rsvp_id());
    meetupMember.setIsOrganizer(apiMember.isOrganizer());
    meetupMember.setHasEnteredRaffle(apiMember.hasEnteredRaffle());
    // Don't update RSVP status or attendance info as they might have been manually set
    meetupMember.setLastUpdated(OffsetDateTime.now());
  }

  /**
   * Updates the member data from a Meetup API response
   */
  public static void updateFromApiResponse(Member member, MeetupAPIClient.RSVP apiMember) {
    member.setName(apiMember.name());
    member.setEmail(apiMember.email());
    member.setLastUpdated(OffsetDateTime.now());
  }

  /**
   * Updates the event data from a Meetup API response
   */
  public static void updateFromApiResponse(MeetupEvent meetupEvent,
      MeetupAPIClient.MeetupEvent apiEvent) {
    meetupEvent.setMeetupId(apiEvent.id());
    meetupEvent.setToken(apiEvent.token());
    meetupEvent.setTitle(apiEvent.title());
    meetupEvent.setDescription(apiEvent.description());
    meetupEvent.setDateTime(apiEvent.dateTime());
    meetupEvent.setEventUrl(apiEvent.eventUrl());
    meetupEvent.setStatus(apiEvent.status());
    meetupEvent.setLastUpdated(OffsetDateTime.now());
  }

  public static void updateFromApiResponse(MeetupEvent meetupEvent,
      EventRecord apiEvent) {
    meetupEvent.setMeetupId(apiEvent.meetupId());
    meetupEvent.setToken(apiEvent.meetupId());
    meetupEvent.setTitle(apiEvent.title());
    meetupEvent.setDescription(apiEvent.description());
    meetupEvent.setDateTime(apiEvent.eventDate());
    meetupEvent.setEventUrl(apiEvent.link());
    meetupEvent.setStatus(null); // TODO
    meetupEvent.setLastUpdated(OffsetDateTime.now());
  }

  public static EventRecordWithRSVPs toEventRecordWithRSVPs(MeetupEventWithRSVPs v) {

    return new EventRecordWithRSVPs(
        Long.parseLong(v.id()),
        v.id(),
        v.title(),
        v.description(),
        v.dateTime(),
        "",
        "",
        v.rsvps().stream().map(r -> new EventRecordWithRSVPs.RSVPMember(
            r.id(), r.name(), r.email(), r.id(), false, false

        )).toList()
    );
  }

  // Event mapping methods
  
  /**
   * Convert Event JPA entity to EventDraftRecord domain model
   */
  public static EventDraftRecord toEventDraftRecord(Event entity) {
    if (entity == null) return null;
    
    return new EventDraftRecord(
        entity.getId(),
        entity.getTitle(),
        entity.getDescription(),
        entity.getStartDateTime(),
        entity.getDuration(),
        entity.getVenueId(),
        entity.getHowToFindUs(),
        entity.getLatitude(),
        entity.getLongitude(),
        entity.getStatus(),
        entity.getPublishStatus(),
        entity.getQuestion(),
        entity.getSelfRsvp(),
        entity.getFeaturedPhotoId(),
        parseJsonToIntegerList(entity.getEventHostsJson()),
        parseJsonToStringList(entity.getTopicsJson()),
        parseJsonToStringList(entity.getAttributesJson()),
        entity.getSpeakerName(),
        entity.getSpeakerBio(),
        entity.getSpeakerCompany(),
        entity.getIsPaidEvent(),
        entity.getFeeAmount(),
        entity.getFeeCurrency(),
        entity.getFeeDescription(),
        entity.getRsvpOpenTime(),
        entity.getRsvpCloseTime(),
        entity.getGuestLimit(),
        entity.getAllowGuests(),
        entity.getCreatedAt(),
        entity.getUpdatedAt(),
        entity.getMeetupEventId(),
        entity.getMeetupEventUrl(),
        entity.getMeetupId(),
        mapSyncStatus(entity.getSyncStatus()),
        entity.getLastSyncedAt(),
        entity.getToken(),
        entity.getPrizesEnabled(),
        entity.getRaffleExecutedAt(),
        entity.getPrizes().stream().map(Mapper::toPrizeRecord).collect(Collectors.toList()),
        entity.getTalks().stream().map(Mapper::toTalkRecord).collect(Collectors.toList()),
        entity.getParticipants().stream().map(Mapper::toParticipantRecord).collect(Collectors.toList())
    );
  }

  /**
   * Convert EventDraftRecord domain model to Event JPA entity
   */
  public static Event toEventEntity(EventDraftRecord record) {
    if (record == null) return null;
    
    Event entity = new Event();
    entity.setId(record.id());
    entity.setTitle(record.title());
    entity.setDescription(record.description());
    entity.setStartDateTime(record.startDateTime());
    entity.setDuration(record.duration());
    entity.setVenueId(record.venueId());
    entity.setHowToFindUs(record.howToFindUs());
    entity.setLatitude(record.latitude());
    entity.setLongitude(record.longitude());
    entity.setStatus(record.status());
    entity.setPublishStatus(record.publishStatus());
    entity.setQuestion(record.question());
    entity.setSelfRsvp(record.selfRsvp());
    entity.setFeaturedPhotoId(record.featuredPhotoId());
    entity.setEventHostsJson(integerListToJson(record.eventHosts()));
    entity.setTopicsJson(stringListToJson(record.topics()));
    entity.setAttributesJson(stringListToJson(record.attributes()));
    entity.setSpeakerName(record.speakerName());
    entity.setSpeakerBio(record.speakerBio());
    entity.setSpeakerCompany(record.speakerCompany());
    entity.setIsPaidEvent(record.isPaidEvent());
    entity.setFeeAmount(record.feeAmount());
    entity.setFeeCurrency(record.feeCurrency());
    entity.setFeeDescription(record.feeDescription());
    entity.setRsvpOpenTime(record.rsvpOpenTime());
    entity.setRsvpCloseTime(record.rsvpCloseTime());
    entity.setGuestLimit(record.guestLimit());
    entity.setAllowGuests(record.allowGuests());
    entity.setCreatedAt(record.createdAt());
    entity.setUpdatedAt(record.updatedAt());
    entity.setMeetupEventId(record.meetupEventId());
    entity.setMeetupEventUrl(record.meetupEventUrl());
    entity.setMeetupId(record.meetupId());
    entity.setSyncStatus(mapSyncStatus(record.syncStatus()));
    entity.setLastSyncedAt(record.lastSyncedAt());
    entity.setToken(record.token());
    entity.setPrizesEnabled(record.prizesEnabled());
    entity.setRaffleExecutedAt(record.raffleExecutedAt());
    
    return entity;
  }
  
  private static EventDraftRecord.SyncStatus mapSyncStatus(Event.SyncStatus entityStatus) {
    if (entityStatus == null) return EventDraftRecord.SyncStatus.NOT_SYNCED;
    return switch (entityStatus) {
      case NOT_SYNCED -> EventDraftRecord.SyncStatus.NOT_SYNCED;
      case SYNCED -> EventDraftRecord.SyncStatus.SYNCED;
      case SYNC_FAILED -> EventDraftRecord.SyncStatus.SYNC_FAILED;
    };
  }
  
  private static Event.SyncStatus mapSyncStatus(EventDraftRecord.SyncStatus recordStatus) {
    if (recordStatus == null) return Event.SyncStatus.NOT_SYNCED;
    return switch (recordStatus) {
      case NOT_SYNCED -> Event.SyncStatus.NOT_SYNCED;
      case SYNCED -> Event.SyncStatus.SYNCED;
      case SYNC_FAILED -> Event.SyncStatus.SYNC_FAILED;
    };
  }

  // Helper methods for JSON serialization of lists
  private static List<Integer> parseJsonToIntegerList(String json) {
    if (json == null || json.trim().isEmpty()) return List.of();
    try {
      // Simple JSON parsing for integer arrays - in production use Jackson
      return List.of(); // TODO: Implement proper JSON parsing
    } catch (Exception e) {
      return List.of();
    }
  }

  private static List<String> parseJsonToStringList(String json) {
    if (json == null || json.trim().isEmpty()) return List.of();
    try {
      // Simple JSON parsing for string arrays - in production use Jackson
      return List.of(); // TODO: Implement proper JSON parsing
    } catch (Exception e) {
      return List.of();
    }
  }

  private static String integerListToJson(List<Integer> list) {
    if (list == null || list.isEmpty()) return null;
    // Simple JSON serialization - in production use Jackson
    return list.toString(); // TODO: Implement proper JSON serialization
  }

  private static String stringListToJson(List<String> list) {
    if (list == null || list.isEmpty()) return null;
    // Simple JSON serialization - in production use Jackson  
    return String.join(",", list); // TODO: Implement proper JSON serialization
  }

  // Speaker mapping methods
  
  /**
   * Convert Speaker JPA entity to SpeakerRecord domain model
   */
  public static SpeakerRecord toSpeakerRecord(Speaker entity) {
    if (entity == null) return null;
    
    return new SpeakerRecord(
        entity.getId(),
        entity.getName(),
        entity.getBio(),
        entity.getProfilePicUrl(),
        entity.getCompany(),
        entity.getTitle(),
        entity.getLinkedinUrl(),
        entity.getTwitterHandle(),
        entity.getGithubHandle(),
        entity.getWebsiteUrl(),
        entity.isActive(),
        entity.getCreatedAt(),
        entity.getUpdatedAt()
    );
  }
  
  /**
   * Convert SpeakerRecord domain model to Speaker JPA entity
   */
  public static Speaker toSpeakerEntity(SpeakerRecord record) {
    if (record == null) return null;
    
    Speaker entity = new Speaker();
    entity.setId(record.id());
    entity.setName(record.name());
    entity.setBio(record.bio());
    entity.setProfilePicUrl(record.profilePicUrl());
    entity.setCompany(record.company());
    entity.setTitle(record.title());
    entity.setLinkedinUrl(record.linkedinUrl());
    entity.setTwitterHandle(record.twitterHandle());
    entity.setGithubHandle(record.githubHandle());
    entity.setWebsiteUrl(record.websiteUrl());
    entity.setActive(record.active());
    entity.setCreatedAt(record.createdAt());
    entity.setUpdatedAt(record.updatedAt());
    
    return entity;
  }
  
  /**
   * Update existing Speaker entity from SpeakerRecord
   */
  public static Speaker updateSpeakerEntity(Speaker entity, SpeakerRecord record) {
    if (entity == null || record == null) return entity;
    
    entity.setName(record.name());
    entity.setBio(record.bio());
    entity.setProfilePicUrl(record.profilePicUrl());
    entity.setCompany(record.company());
    entity.setTitle(record.title());
    entity.setLinkedinUrl(record.linkedinUrl());
    entity.setTwitterHandle(record.twitterHandle());
    entity.setGithubHandle(record.githubHandle());
    entity.setWebsiteUrl(record.websiteUrl());
    entity.setActive(record.active());
    
    return entity;
  }
  
  // Talk mapping methods
  
  /**
   * Convert Talk JPA entity to TalkRecord domain model
   */
  public static TalkRecord toTalkRecord(Talk entity) {
    if (entity == null) return null;
    
    List<Long> speakerIds = entity.getSpeakers().stream()
        .map(Speaker::getId)
        .toList();
    
    return new TalkRecord(
        entity.getId(),
        entity.getTitle(),
        entity.getDescription(),
        entity.getDurationMinutes(),
        entity.getOrderIndex(),
        speakerIds,
        entity.getCreatedAt(),
        entity.getUpdatedAt()
    );
  }
  
  /**
   * Convert TalkRecord domain model to Talk JPA entity
   */
  public static Talk toTalkEntity(TalkRecord record) {
    if (record == null) return null;
    
    Talk entity = new Talk();
    entity.setId(record.id());
    entity.setTitle(record.title());
    entity.setDescription(record.description());
    entity.setDurationMinutes(record.durationMinutes());
    entity.setOrderIndex(record.orderIndex());
    entity.setCreatedAt(record.createdAt());
    entity.setUpdatedAt(record.updatedAt());
    
    return entity;
  }
  
  /**
   * Update existing Talk entity from TalkRecord
   */
  public static Talk updateTalkEntity(Talk entity, TalkRecord record) {
    if (entity == null || record == null) return entity;
    
    entity.setTitle(record.title());
    entity.setDescription(record.description());
    entity.setDurationMinutes(record.durationMinutes());
    entity.setOrderIndex(record.orderIndex());
    
    return entity;
  }
}