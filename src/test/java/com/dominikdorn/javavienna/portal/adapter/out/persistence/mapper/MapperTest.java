package com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.domain.model.*;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Member;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Participant;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Prize;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.PrizeTemplate;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Speaker;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Talk;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class MapperTest {

    @Test
    void testToEventRecord() {
        // Given
        Event event = new Event();
        event.setId(1L);
        event.setMeetupId("event123");
        event.setTitle("Test Event");
        event.setDescription("Description");
        OffsetDateTime now = OffsetDateTime.now();
        event.setStartDateTime(now);
        event.setMeetupEventUrl("http://event.url");

        // When
        EventRecord eventRecord = EntityToDomainMapper.toEventRecord(event);

        // Then
        assertEquals(event.getId(), eventRecord.id());
        assertEquals(event.getMeetupId(), eventRecord.meetupId());
        assertEquals(event.getTitle(), eventRecord.title());
        assertEquals(event.getDescription(), eventRecord.description());
        assertEquals(event.getStartDateTime(), eventRecord.eventDate());
        assertNull(eventRecord.venue()); // No venue in original entity
        assertEquals(event.getMeetupEventUrl(), eventRecord.link());
    }

    @Test
    void testToMemberRecord() {
        // Given
        Member member = new Member();
        member.setId(1L);
        member.setMeetupId("member123");
        member.setName("John Doe");
        member.setEmail("john@example.com");
        member.setLastUpdated(OffsetDateTime.now());

        // When
        MemberRecord memberRecord = EntityToDomainMapper.toMemberRecord(member);

        // Then
        assertEquals(member.getId(), memberRecord.id());
        assertEquals(member.getMeetupId(), memberRecord.meetupId());
        assertEquals(member.getName(), memberRecord.name());
        assertEquals(member.getEmail(), memberRecord.email());
        assertEquals(member.getLastUpdated(), memberRecord.lastUpdated());
    }

    @Test
    void testToParticipantRecord() {
        // Given
        Member member = new Member();
        member.setId(1L);
        member.setMeetupId("member123");
        member.setName("John Doe");
        member.setEmail("john@example.com");

        Event event = new Event();
        event.setId(1L);
        event.setMeetupId("event123");
        event.setTitle("Test Event");

        Participant participant = new Participant();
        participant.setId(1L);
        participant.setMember(member);
        participant.setEvent(event);
        participant.setRsvpId("rsvp123");
        participant.setIsOrganizer(false);
        participant.setHasEnteredRaffle(false);
        participant.setRsvpStatus(Participant.RSVPStatus.YES);
        participant.setAttendanceStatus(Participant.AttendanceStatus.UNKNOWN);

        // When
        ParticipantRecord participantRecord = EntityToDomainMapper.toParticipantRecord(participant);

        // Then
        assertEquals(participant.getId(), participantRecord.id());
        assertNotNull(participantRecord.member());
        assertEquals(member.getId(), participantRecord.member().id());
        assertNotNull(participantRecord.event());
        assertEquals(event.getId(), participantRecord.event().id());
        assertEquals(participant.getRsvpId(), participantRecord.rsvpId());
        assertEquals(participant.getIsOrganizer(), participantRecord.isOrganizer());
        assertEquals(participant.getHasEnteredRaffle(), participantRecord.hasEnteredRaffle());
        assertEquals(ParticipantRecord.RsvpStatus.YES, participantRecord.rsvpStatus());
        assertEquals(ParticipantRecord.AttendanceStatus.UNKNOWN, participantRecord.attendanceStatus());
    }

    @Test
    void testToPrizeRecord() {
        // Given
        Event event = new Event();
        event.setId(1L);
        event.setMeetupId("event123");
        event.setTitle("Test Event");

        Prize prize = new Prize();
        prize.setId(1L);
        prize.setName("Test Prize");
        prize.setDescription("Prize Description");
        prize.setTemplateText("Template Text");
        prize.setVoucherCode("VOUCHER123");
        prize.setValidUntil(LocalDate.now().plusDays(30));
        prize.setEvent(event);

        // When
        PrizeRecord prizeRecord = EntityToDomainMapper.toPrizeRecord(prize);

        // Then
        assertEquals(prize.getId(), prizeRecord.id());
        assertEquals(prize.getName(), prizeRecord.name());
        assertEquals(prize.getDescription(), prizeRecord.description());
        assertEquals(prize.getTemplateText(), prizeRecord.templateText());
        assertEquals(prize.getVoucherCode(), prizeRecord.voucherCode());
        assertEquals(prize.getValidUntil(), prizeRecord.validUntil());
        assertNull(prizeRecord.winner());
        assertEquals(1L, prizeRecord.eventId()); // Event ID from the associated event
    }

    @Test
    void testToPrizeTemplateRecord() {
        // Given
        PrizeTemplate template = new PrizeTemplate();
        template.setId(1L);
        template.setName("Template Name");
        template.setDescription("Template Description");
        template.setTemplateText("Template Text");
        template.setVoucherCode("DEFAULT_CODE");
        template.setValidUntil(LocalDate.now().plusDays(90));

        // When
        PrizeTemplateRecord templateRecord = EntityToDomainMapper.toPrizeTemplateRecord(template);

        // Then
        assertEquals(template.getId(), templateRecord.id());
        assertEquals(template.getName(), templateRecord.name());
        assertEquals(template.getDescription(), templateRecord.description());
        assertEquals(template.getTemplateText(), templateRecord.templateText());
        assertEquals(template.getVoucherCode(), templateRecord.voucherCode());
        assertEquals(template.getValidUntil(), templateRecord.validUntil());
    }

    @Test
    void testToEventDraftRecord() {
        // Given
        Event event = new Event();
        event.setId(1L);
        event.setTitle("Test Event");
        event.setDescription("Description");
        event.setStartDateTime(OffsetDateTime.now());
        event.setDuration("PT2H");
        event.setVenueId("venue123");
        event.setHowToFindUs("Main entrance");
        event.setLatitude(48.2082);
        event.setLongitude(16.3738);
        // Status is stored as String in the entity
        event.setPublishStatus("DRAFT");
        event.setQuestion("Any questions?");
        event.setSelfRsvp(true);
        event.setFeaturedPhotoId(123);
        event.setSpeakerName("John Doe");
        event.setSpeakerBio("Speaker bio");
        event.setSpeakerCompany("Company Inc");
        event.setIsPaidEvent(false);
        event.setFeeAmount(0.0);
        event.setFeeCurrency("EUR");
        event.setFeeDescription("");
        event.setGuestLimit(100);
        event.setAllowGuests(true);
        event.setCreatedAt(OffsetDateTime.now());
        event.setUpdatedAt(OffsetDateTime.now());
        event.setMeetupId("meetup123");
        event.setSyncStatus(Event.SyncStatus.NOT_SYNCED);
        event.setPrizesEnabled(false);

        // When
        EventDraftRecord record = EntityToDomainMapper.toEventDraftRecord(event);

        // Then
        assertEquals(event.getId(), record.id());
        assertEquals(event.getTitle(), record.title());
        assertEquals(event.getDescription(), record.description());
        assertEquals(event.getStartDateTime(), record.startDateTime());
        assertEquals(event.getLatitude(), record.latitude());
        assertEquals(event.getLongitude(), record.longitude());
        assertEquals(EventDraftRecord.SyncStatus.NOT_SYNCED, record.syncStatus());
        assertEquals(event.getPrizesEnabled(), record.prizesEnabled());
    }

    @Test
    void testToSpeakerRecord() {
        // Given
        Speaker speaker = new Speaker();
        speaker.setId(1L);
        speaker.setName("John Doe");
        speaker.setBio("Speaker bio");
        speaker.setProfilePicUrl("http://pic.url");
        speaker.setCompany("Company Inc");
        speaker.setTitle("Senior Developer");
        speaker.setLinkedinUrl("http://linkedin.com/john");
        speaker.setTwitterHandle("@johndoe");
        speaker.setGithubHandle("johndoe");
        speaker.setWebsiteUrl("http://johndoe.com");
        speaker.setActive(true);
        LocalDateTime now = LocalDateTime.now();
        speaker.setCreatedAt(now);
        speaker.setUpdatedAt(now);

        // When
        SpeakerRecord speakerRecord = EntityToDomainMapper.toSpeakerRecord(speaker);

        // Then
        assertEquals(speaker.getId(), speakerRecord.id());
        assertEquals(speaker.getName(), speakerRecord.name());
        assertEquals(speaker.getBio(), speakerRecord.bio());
        assertEquals(speaker.getProfilePicUrl(), speakerRecord.profilePicUrl());
        assertEquals(speaker.getCompany(), speakerRecord.company());
        assertEquals(speaker.getTitle(), speakerRecord.title());
        assertEquals(speaker.getLinkedinUrl(), speakerRecord.linkedinUrl());
        assertEquals(speaker.getTwitterHandle(), speakerRecord.twitterHandle());
        assertEquals(speaker.getGithubHandle(), speakerRecord.githubHandle());
        assertEquals(speaker.getWebsiteUrl(), speakerRecord.websiteUrl());
        assertEquals(speaker.isActive(), speakerRecord.active());
        assertEquals(speaker.getCreatedAt(), speakerRecord.createdAt());
        assertEquals(speaker.getUpdatedAt(), speakerRecord.updatedAt());
    }

    @Test
    void testToSpeakerRecordWithNull() {
        // When
        SpeakerRecord speakerRecord = EntityToDomainMapper.toSpeakerRecord(null);

        // Then
        assertNull(speakerRecord);
    }

    @Test
    void testToTalkRecord() {
        // Given
        Event event = new Event();
        event.setId(1L);
        
        Speaker speaker1 = new Speaker();
        speaker1.setId(1L);
        speaker1.setName("Speaker 1");
        
        Speaker speaker2 = new Speaker();
        speaker2.setId(2L);
        speaker2.setName("Speaker 2");
        
        Talk talk = new Talk();
        talk.setId(1L);
        talk.setTitle("Talk Title");
        talk.setDescription("Talk Description");
        talk.setDurationMinutes(45);
        talk.setOrderIndex(1);
        talk.setEvent(event);
        talk.setSpeakers(new HashSet<>(Arrays.asList(speaker1, speaker2)));
        LocalDateTime now = LocalDateTime.now();
        talk.setCreatedAt(now);
        talk.setUpdatedAt(now);

        // When
        TalkRecord talkRecord = EntityToDomainMapper.toTalkRecord(talk);

        // Then
        assertEquals(talk.getId(), talkRecord.id());
        assertEquals(talk.getTitle(), talkRecord.title());
        assertEquals(talk.getDescription(), talkRecord.description());
        assertEquals(talk.getDurationMinutes(), talkRecord.durationMinutes());
        assertEquals(talk.getOrderIndex(), talkRecord.orderIndex());
        assertEquals(2, talkRecord.speakerIds().size());
        assertTrue(talkRecord.speakerIds().contains(1L));
        assertTrue(talkRecord.speakerIds().contains(2L));
        assertEquals(talk.getCreatedAt(), talkRecord.createdAt());
        assertEquals(talk.getUpdatedAt(), talkRecord.updatedAt());
    }

    @Test
    void testToTalkRecordWithNull() {
        // When
        TalkRecord talkRecord = EntityToDomainMapper.toTalkRecord(null);

        // Then
        assertNull(talkRecord);
    }

    @Test
    void testAttendanceStatusMapping() {
        // Test all attendance status mappings
        assertEquals(ParticipantRecord.AttendanceStatus.ATTENDED,
                EntityToDomainMapper.fromJpaAttendanceStatus(Participant.AttendanceStatus.ATTENDED));
        assertEquals(ParticipantRecord.AttendanceStatus.NO_SHOW,
                EntityToDomainMapper.fromJpaAttendanceStatus(Participant.AttendanceStatus.NO_SHOW));
        assertEquals(ParticipantRecord.AttendanceStatus.UNKNOWN,
                EntityToDomainMapper.fromJpaAttendanceStatus(Participant.AttendanceStatus.UNKNOWN));
        assertEquals(ParticipantRecord.AttendanceStatus.UNKNOWN,
                EntityToDomainMapper.fromJpaAttendanceStatus(null));

        // Test reverse mappings
        assertEquals(Participant.AttendanceStatus.ATTENDED,
                EntityToDomainMapper.toJpaAttendanceStatus(ParticipantRecord.AttendanceStatus.ATTENDED));
        assertEquals(Participant.AttendanceStatus.NO_SHOW,
                EntityToDomainMapper.toJpaAttendanceStatus(ParticipantRecord.AttendanceStatus.NO_SHOW));
        assertEquals(Participant.AttendanceStatus.UNKNOWN,
                EntityToDomainMapper.toJpaAttendanceStatus(ParticipantRecord.AttendanceStatus.UNKNOWN));
        assertEquals(Participant.AttendanceStatus.UNKNOWN,
                EntityToDomainMapper.toJpaAttendanceStatus(null));
    }

    @Test
    void testRsvpStatusMapping() {
        // Test all RSVP status mappings
        assertEquals(ParticipantRecord.RsvpStatus.YES,
                EntityToDomainMapper.fromJpaRsvpStatus(Participant.RSVPStatus.YES));
        assertEquals(ParticipantRecord.RsvpStatus.NO,
                EntityToDomainMapper.fromJpaRsvpStatus(Participant.RSVPStatus.NO));
        assertEquals(ParticipantRecord.RsvpStatus.NO,
                EntityToDomainMapper.fromJpaRsvpStatus(null));

        // Test reverse mappings
        assertEquals(Participant.RSVPStatus.YES,
                EntityToDomainMapper.toJpaRsvpStatus(ParticipantRecord.RsvpStatus.YES));
        assertEquals(Participant.RSVPStatus.NO,
                EntityToDomainMapper.toJpaRsvpStatus(ParticipantRecord.RsvpStatus.NO));
        assertEquals(Participant.RSVPStatus.NO,
                EntityToDomainMapper.toJpaRsvpStatus(null));
    }

    @Test
    void testParticipantSourceMapping() {
        // Test all participant source mappings
        assertEquals(ParticipantRecord.ParticipantSource.MEETUP,
                EntityToDomainMapper.fromJpaParticipantSource(Participant.ParticipantSource.MEETUP));
        assertEquals(ParticipantRecord.ParticipantSource.CSV,
                EntityToDomainMapper.fromJpaParticipantSource(Participant.ParticipantSource.CSV));
        assertEquals(ParticipantRecord.ParticipantSource.BOTH,
                EntityToDomainMapper.fromJpaParticipantSource(Participant.ParticipantSource.BOTH));
        assertEquals(ParticipantRecord.ParticipantSource.MEETUP,
                EntityToDomainMapper.fromJpaParticipantSource(null));

        // Test reverse mappings
        assertEquals(Participant.ParticipantSource.MEETUP,
                EntityToDomainMapper.toJpaParticipantSource(ParticipantRecord.ParticipantSource.MEETUP));
        assertEquals(Participant.ParticipantSource.CSV,
                EntityToDomainMapper.toJpaParticipantSource(ParticipantRecord.ParticipantSource.CSV));
        assertEquals(Participant.ParticipantSource.BOTH,
                EntityToDomainMapper.toJpaParticipantSource(ParticipantRecord.ParticipantSource.BOTH));
        assertEquals(Participant.ParticipantSource.MEETUP,
                EntityToDomainMapper.toJpaParticipantSource(null));
    }
}