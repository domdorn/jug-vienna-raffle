package com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Company;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Member;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Participant;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Prize;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.PrizeTemplate;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Speaker;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.SpeakerBadge;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.SpeakerCompany;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Sponsorship;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Talk;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.TalkResource;
// Import Java class for API models
import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord.AttendanceStatus;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord.RsvpStatus;
import com.dominikdorn.javavienna.portal.domain.model.PrizeRecord;
import com.dominikdorn.javavienna.portal.domain.model.PrizeTemplateRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

/**
 * Mapper utility class to convert between JPA entities and domain records
 */
@Component
public class EntityToDomainMapper {


  /**
   * Convert JPA Member to domain MemberRecord
   */
  public MemberRecord toMemberRecord(Member entity) {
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
   * Convert JPA Event to domain EventRecord
   */
  public EventRecord toEventRecord(Event entity) {
      if (entity == null) {
          return null;
      }

    return new EventRecord(
        entity.getId(),
        entity.getMeetupId(),
        entity.getTitle(),
        entity.getDescription(),
        entity.getStartDateTime(),
        null, // venue is not in the entity
        entity.getMeetupEventUrl()
    );
  }
  
  /**
   * Update Event entity from API response
   */
  public void updateFromApiResponse(Event entity, EventRecord apiEvent) {
      entity.setTitle(apiEvent.title());
      entity.setDescription(apiEvent.description());
      entity.setStartDateTime(apiEvent.eventDate());
      entity.setMeetupEventUrl(apiEvent.link());
      entity.setSyncStatus(Event.SyncStatus.SYNCED);
      entity.setLastSyncedAt(OffsetDateTime.now());
  }

  /**
   * Convert JPA Participant to domain ParticipantRecord
   */
  public ParticipantRecord toParticipantRecord(Participant entity) {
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
  public PrizeRecord toPrizeRecord(Prize entity) {
      if (entity == null) {
          return null;
      }

    return new PrizeRecord(
        entity.getId(),
        entity.getName(),
        entity.getDescription(),
        entity.getTemplateText(),
        toParticipantRecord(entity.getWinner()),
        entity.getEvent() != null ? entity.getEvent().getId() : null,
        entity.getVoucherCode(),
        entity.getValidUntil()
    );
  }

  /**
   * Convert JPA Prize to domain PrizeRecord without winner details (to avoid circular dependency)
   */
  public PrizeRecord toPrizeRecordWithoutWinner(Prize entity) {
      if (entity == null) {
          return null;
      }

    return new PrizeRecord(
        entity.getId(),
        entity.getName(),
        entity.getDescription(),
        entity.getTemplateText(),
        null, // No winner to avoid circular dependency
        entity.getEvent() != null ? entity.getEvent().getId() : null,
        entity.getVoucherCode(),
        entity.getValidUntil()
    );
  }

  /**
   * Convert JPA PrizeTemplate to domain PrizeTemplateRecord
   */
  public PrizeTemplateRecord toPrizeTemplateRecord(PrizeTemplate entity) {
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

  // TODO: Remove these methods after updating all callers
  /*
  public RaffleRecord toRaffleRecord(Raffle entity, boolean includePrizes) {
      return null;
  }

  public RaffleRecord toRaffleRecord(Raffle entity) {
    return null;
  }
  */

  /**
   * Convert JPA AttendanceStatus to domain model AttendanceStatus
   */
  public AttendanceStatus fromJpaAttendanceStatus(Participant.AttendanceStatus status) {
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
  public Participant.AttendanceStatus toJpaAttendanceStatus(AttendanceStatus status) {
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
  public RsvpStatus fromJpaRsvpStatus(Participant.RSVPStatus status) {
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
  public Participant.RSVPStatus toJpaRsvpStatus(RsvpStatus status) {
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
  public ParticipantRecord.ParticipantSource fromJpaParticipantSource(Participant.ParticipantSource source) {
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
  public Participant.ParticipantSource toJpaParticipantSource(ParticipantRecord.ParticipantSource source) {
      if (source == null) {
          return Participant.ParticipantSource.MEETUP; // Default to MEETUP
      }

    return switch (source) {
      case MEETUP -> Participant.ParticipantSource.MEETUP;
      case CSV -> Participant.ParticipantSource.CSV;
      case BOTH -> Participant.ParticipantSource.BOTH;
    };
  }

  // TODO: Remove after refactoring complete
  /*
  public void updateFromApiResponse(MeetupMember meetupMember,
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
  */




  // Event mapping methods
  
  /**
   * Convert Event JPA entity to EventDraftRecord domain model
   */
  public EventDraftRecord toEventDraftRecord(Event entity) {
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
        entity.getPrizes().stream().map(this::toPrizeRecord).collect(Collectors.toList()),
        entity.getTalks().stream().map(this::toTalkRecord).collect(Collectors.toList()),
        entity.getParticipants().stream().map(this::toParticipantRecord).collect(Collectors.toList())
    );
  }

  /**
   * Convert EventDraftRecord domain model to Event JPA entity
   * This method should not be used directly - use updateEventEntity instead
   */
  public Event toEventEntity(EventDraftRecord record) {
    if (record == null) return null;
    
    Event entity = new Event();
    updateEventEntity(entity, record);
    
    return entity;
  }
  
  /**
   * Update existing Event JPA entity from EventDraftRecord domain model
   * This method preserves existing relationships (talks, prizes, participants)
   */
  public void updateEventEntity(Event entity, EventDraftRecord record) {
    if (entity == null || record == null) return;
    
    // Only update fields, not relationships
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
    entity.setMeetupId(record.meetupEventId());
    entity.setMeetupEventUrl(record.meetupEventUrl());
    entity.setSyncStatus(mapSyncStatus(record.syncStatus()));
    entity.setLastSyncedAt(record.lastSyncedAt());
    entity.setToken(record.token());
    entity.setPrizesEnabled(record.prizesEnabled());
    entity.setRaffleExecutedAt(record.raffleExecutedAt());
    
    // Do NOT touch the collections (talks, prizes, participants) here
    // They are managed separately through their own services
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
  public SpeakerRecord toSpeakerRecord(Speaker entity) {
    if (entity == null) return null;
    
    return new SpeakerRecord(
        entity.getId(),
        entity.getName(),
        entity.getBio(),
        entity.getProfilePicUrl(),
        entity.getProfileImage() != null ? entity.getProfileImage().getUuid() : null,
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
  public Speaker toSpeakerEntity(SpeakerRecord record) {
    if (record == null) return null;
    
    Speaker entity = new Speaker();
    entity.setId(record.id());
    entity.setName(record.name());
    entity.setBio(record.bio());
    entity.setProfilePicUrl(record.profilePicUrl());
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
  public Speaker updateSpeakerEntity(Speaker entity, SpeakerRecord record) {
    if (entity == null || record == null) return entity;
    
    entity.setName(record.name());
    entity.setBio(record.bio());
    entity.setProfilePicUrl(record.profilePicUrl());
    // Note: profileImage relationship needs to be handled separately by the persistence adapter
    // since it requires loading the Image entity from the database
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
  public TalkRecord toTalkRecord(Talk entity) {
    if (entity == null) return null;
    
    List<Long> speakerIds = entity.getSpeakers().stream()
        .map(Speaker::getId)
        .toList();
    
    List<TalkResourceRecord> resources = entity.getResources().stream()
        .map(this::toTalkResourceRecord)
        .toList();
    
    return new TalkRecord(
        entity.getId(),
        entity.getTitle(),
        entity.getDescription(),
        entity.getDurationMinutes(),
        entity.getOrderIndex(),
        speakerIds,
        entity.getTalkLanguage(),
        entity.getSlidesLanguage(),
        entity.getCreatedAt(),
        entity.getUpdatedAt(),
        resources
    );
  }
  
  /**
   * Convert TalkRecord domain model to Talk JPA entity
   */
  public Talk toTalkEntity(TalkRecord record) {
    if (record == null) return null;
    
    Talk entity = new Talk();
    entity.setId(record.id());
    entity.setTitle(record.title());
    entity.setDescription(record.description());
    entity.setDurationMinutes(record.durationMinutes());
    entity.setOrderIndex(record.orderIndex());
    entity.setTalkLanguage(record.talkLanguage());
    entity.setSlidesLanguage(record.slidesLanguage());
    entity.setCreatedAt(record.createdAt());
    entity.setUpdatedAt(record.updatedAt());
    
    // Note: resources must be set separately by the persistence adapter
    
    return entity;
  }
  
  /**
   * Update existing Talk entity from TalkRecord
   */
  public Talk updateTalkEntity(Talk entity, TalkRecord record) {
    if (entity == null || record == null) return entity;
    
    entity.setTitle(record.title());
    entity.setDescription(record.description());
    entity.setDurationMinutes(record.durationMinutes());
    entity.setOrderIndex(record.orderIndex());
    entity.setTalkLanguage(record.talkLanguage());
    entity.setSlidesLanguage(record.slidesLanguage());
    
    // Note: resources must be updated separately by the persistence adapter
    
    return entity;
  }
  
  // Company mapping methods
  
  /**
   * Convert Company JPA entity to CompanyRecord domain model
   */
  public CompanyRecord toCompanyRecord(Company entity) {
    if (entity == null) return null;
    
    return new CompanyRecord(
        entity.getId(),
        entity.getName(),
        entity.getLogoUrl(),
        entity.getLogoImage() != null ? entity.getLogoImage().getUuid() : null,
        entity.getWebsiteUrl(),
        entity.getDescription(),
        entity.getCreatedAt(),
        entity.getUpdatedAt()
    );
  }
  
  /**
   * Convert CompanyRecord domain model to Company JPA entity
   */
  public Company toCompanyEntity(CompanyRecord record) {
    if (record == null) return null;
    
    Company entity = new Company();
    entity.setId(record.id());
    entity.setName(record.name());
    entity.setLogoUrl(record.logoUrl());
    entity.setWebsiteUrl(record.websiteUrl());
    entity.setDescription(record.description());
    
    return entity;
  }
  
  /**
   * Update existing Company entity from CompanyRecord
   */
  public Company updateCompanyEntity(Company entity, CompanyRecord record) {
    if (entity == null || record == null) return entity;
    
    entity.setName(record.name());
    entity.setLogoUrl(record.logoUrl());
    entity.setWebsiteUrl(record.websiteUrl());
    entity.setDescription(record.description());
    
    return entity;
  }
  
  // SpeakerCompany mapping methods
  
  /**
   * Convert SpeakerCompany JPA entity to SpeakerCompanyRecord domain model
   */
  public SpeakerCompanyRecord toSpeakerCompanyRecord(SpeakerCompany entity) {
    if (entity == null) return null;
    
    return new SpeakerCompanyRecord(
        entity.getId(),
        entity.getSpeaker().getId(),
        entity.getCompany().getId(),
        entity.getStartDate(),
        entity.getEndDate(),
        entity.getJobTitle(),
        entity.getCurrent(),
        entity.getCreatedAt(),
        entity.getUpdatedAt()
    );
  }
  
  /**
   * Convert SpeakerCompanyRecord domain model to SpeakerCompany JPA entity
   */
  public SpeakerCompany toSpeakerCompanyEntity(SpeakerCompanyRecord record) {
    if (record == null) return null;
    
    SpeakerCompany entity = new SpeakerCompany();
    entity.setId(record.id());
    entity.setStartDate(record.startDate());
    entity.setEndDate(record.endDate());
    entity.setJobTitle(record.jobTitle());
    entity.setCurrent(record.current());
    
    // Note: speaker and company must be set separately by the persistence adapter
    
    return entity;
  }
  
  // Sponsorship mapping methods
  
  /**
   * Convert Sponsorship JPA entity to SponsorshipRecord domain model
   */
  public SponsorshipRecord toSponsorshipRecord(Sponsorship entity) {
    if (entity == null) return null;
    
    return new SponsorshipRecord(
        entity.getId(),
        entity.getCompany().getId(),
        entity.getFromDate(),
        entity.getToDate(),
        entity.getSponsorshipLevel(),
        entity.getNotes(),
        null, // createdAt not available in entity
        null  // updatedAt not available in entity
    );
  }
  
  /**
   * Convert SponsorshipRecord domain model to Sponsorship JPA entity
   */
  public Sponsorship toSponsorshipEntity(SponsorshipRecord record) {
    if (record == null) return null;
    
    Sponsorship entity = new Sponsorship();
    entity.setId(record.id());
    entity.setFromDate(record.fromDate());
    entity.setToDate(record.toDate());
    entity.setSponsorshipLevel(record.sponsorshipLevel());
    entity.setNotes(record.notes());
    
    // Note: company must be set separately by the persistence adapter
    
    return entity;
  }

  /**
   * Convert JPA SpeakerBadge to domain SpeakerBadgeRecord
   */
  public SpeakerBadgeRecord toSpeakerBadgeRecord(SpeakerBadge entity) {
    if (entity == null) {
      return null;
    }
    
    return new SpeakerBadgeRecord(
        entity.getId(),
        entity.getName(),
        entity.getDescription(),
        entity.getIconUrl(),
        entity.getCreatedAt(),
        entity.getUpdatedAt()
    );
  }
  
  /**
   * Convert domain SpeakerBadgeRecord to JPA SpeakerBadge
   */
  public SpeakerBadge toSpeakerBadgeEntity(SpeakerBadgeRecord badge) {
    if (badge == null) {
      return null;
    }
    
    SpeakerBadge entity = new SpeakerBadge();
    entity.setId(badge.id());
    entity.setName(badge.name());
    entity.setDescription(badge.description());
    entity.setIconUrl(badge.iconUrl());
    if (badge.createdAt() != null) {
      entity.setCreatedAt(badge.createdAt());
    }
    if (badge.updatedAt() != null) {
      entity.setUpdatedAt(badge.updatedAt());
    }
    
    return entity;
  }
  
  /**
   * Update existing SpeakerBadge entity with data from SpeakerBadgeRecord
   */
  public SpeakerBadge updateSpeakerBadgeEntity(SpeakerBadge entity, SpeakerBadgeRecord badge) {
    if (entity == null || badge == null) {
      return entity;
    }
    
    entity.setName(badge.name());
    entity.setDescription(badge.description());
    entity.setIconUrl(badge.iconUrl());
    
    return entity;
  }
  
  // TalkResource mapping methods
  
  /**
   * Convert TalkResource JPA entity to TalkResourceRecord domain model
   */
  public TalkResourceRecord toTalkResourceRecord(TalkResource entity) {
    if (entity == null) return null;
    
    return new TalkResourceRecord(
        entity.getId(),
        entity.getTalk().getId(),
        mapResourceType(entity.getResourceType()),
        entity.getUrl(),
        entity.getTitle(),
        entity.getOrderIndex(),
        entity.getCreatedAt(),
        entity.getUpdatedAt()
    );
  }
  
  /**
   * Convert TalkResourceRecord domain model to TalkResource JPA entity
   */
  public TalkResource toTalkResourceEntity(TalkResourceRecord record) {
    if (record == null) return null;
    
    TalkResource entity = new TalkResource();
    entity.setId(record.id());
    entity.setResourceType(mapResourceType(record.resourceType()));
    entity.setUrl(record.url());
    entity.setTitle(record.title());
    entity.setOrderIndex(record.orderIndex());
    entity.setCreatedAt(record.createdAt());
    entity.setUpdatedAt(record.updatedAt());
    
    // Note: talk must be set separately by the persistence adapter
    
    return entity;
  }
  
  private TalkResourceRecord.ResourceType mapResourceType(TalkResource.ResourceType entityType) {
    if (entityType == null) return null;
    return switch (entityType) {
      case SLIDES -> TalkResourceRecord.ResourceType.SLIDES;
      case CODE -> TalkResourceRecord.ResourceType.CODE;
      case VIDEO -> TalkResourceRecord.ResourceType.VIDEO;
    };
  }
  
  private TalkResource.ResourceType mapResourceType(TalkResourceRecord.ResourceType recordType) {
    if (recordType == null) return null;
    return switch (recordType) {
      case SLIDES -> TalkResource.ResourceType.SLIDES;
      case CODE -> TalkResource.ResourceType.CODE;
      case VIDEO -> TalkResource.ResourceType.VIDEO;
    };
  }
}