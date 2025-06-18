package com.vaadin.demo.application.domain.model;

import com.vaadin.demo.application.adapter.Mapper;
import com.vaadin.demo.application.adapter.out.persistence.data.MeetupEvent;
import com.vaadin.demo.application.adapter.out.persistence.data.Member;
import com.vaadin.demo.application.adapter.out.persistence.data.Participant;
import com.vaadin.demo.application.adapter.out.persistence.data.Prize;
import com.vaadin.demo.application.adapter.out.persistence.data.Raffle;
import com.vaadin.demo.application.adapter.out.persistence.data.Speaker;
import com.vaadin.demo.application.adapter.out.persistence.data.Talk;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MapperTest {

    @Test
    void testToEventRecord() {
        // Given
        MeetupEvent event = new MeetupEvent();
        event.setId(1L);
        event.setMeetupId("event123");
        event.setTitle("Test Event");
        event.setDescription("Description");
        OffsetDateTime now = OffsetDateTime.now();
        event.setDateTime(now);
        event.setEventUrl("http://event.url");
        event.setStatus("active");

        // When
        EventRecord eventRecord = Mapper.toEventRecord(event);

        // Then
        assertEquals(event.getId(), eventRecord.id());
        assertEquals(event.getMeetupId(), eventRecord.meetupId());
        assertEquals(event.getTitle(), eventRecord.title());
        assertEquals(event.getDescription(), eventRecord.description());
        assertEquals(event.getDateTime(), eventRecord.eventDate());
        assertNull(eventRecord.venue()); // No venue in original entity
        assertEquals(event.getEventUrl(), eventRecord.link());
    }

    @Test
    void testToMemberRecord() {
        // Given
        Member member = new Member();
        member.setId(1L);
        member.setMeetupId("member123");
        member.setName("John Doe");
        member.setEmail("john@example.com");
        OffsetDateTime now = OffsetDateTime.now();
        member.setLastUpdated(now);

        // When
        MemberRecord memberRecord = Mapper.toMemberRecord(member);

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

        MeetupEvent event = new MeetupEvent();
        event.setId(1L);
        event.setMeetupId("event123");
        event.setTitle("Test Event");

        Participant participant = new Participant();
        participant.setId(1L);
        participant.setMember(member);
        participant.setMeetupEvent(event);
        participant.setRsvpId("rsvp123");
        participant.setIsOrganizer(false);
        participant.setHasEnteredRaffle(false);
        participant.setRsvpStatus(Participant.RSVPStatus.YES);
        participant.setAttendanceStatus(Participant.AttendanceStatus.UNKNOWN);

        // When
        ParticipantRecord participantRecord = Mapper.toParticipantRecord(participant);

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
        MeetupEvent event = new MeetupEvent();
        event.setId(1L);
        event.setMeetupId("event123");
        event.setTitle("Test Event");

        Raffle raffle = new Raffle();
        raffle.setId(1L);
        raffle.setEvent(event);
        raffle.setMeetup_event_id(event.getMeetupId());

        Member member = new Member();
        member.setId(1L);
        member.setMeetupId("member123");
        member.setName("John Doe");

        Participant winner = new Participant();
        winner.setId(1L);
        winner.setMember(member);
        winner.setMeetupEvent(event);

        Prize prize = new Prize();
        prize.setId(1L);
        prize.setName("Test Prize");
        prize.setRaffle(raffle);
        prize.setWinner(winner);

        // When
        PrizeRecord prizeRecord = Mapper.toPrizeRecord(prize);

        // Then
        assertEquals(prize.getId(), prizeRecord.id());
        assertEquals(prize.getName(), prizeRecord.name());
        assertNotNull(prizeRecord.winner());
        assertEquals(winner.getId(), prizeRecord.winner().id());
        assertNotNull(prizeRecord.raffle());
        assertEquals(raffle.getId(), prizeRecord.raffle().id());
    }

    @Test
    void testToRaffleRecord() {
        // Given
        MeetupEvent event = new MeetupEvent();
        event.setId(1L);
        event.setMeetupId("event123");
        event.setTitle("Test Event");

        Raffle raffle = new Raffle();
        raffle.setId(1L);
        raffle.setEvent(event);
        raffle.setMeetup_event_id(event.getMeetupId());

        Member member = new Member();
        member.setId(1L);
        member.setMeetupId("member123");
        member.setName("John Doe");

        Participant winner = new Participant();
        winner.setId(1L);
        winner.setMember(member);
        winner.setMeetupEvent(event);

        Prize prize1 = new Prize();
        prize1.setId(1L);
        prize1.setName("Prize 1");
        prize1.setRaffle(raffle);
        prize1.setWinner(winner);

        Prize prize2 = new Prize();
        prize2.setId(2L);
        prize2.setName("Prize 2");
        prize2.setRaffle(raffle);

        raffle.setPrizes(Set.of(prize1, prize2));

        // When
        RaffleRecord raffleRecord = Mapper.toRaffleRecord(raffle);

        // Then
        assertEquals(raffle.getId(), raffleRecord.id());
        assertNotNull(raffleRecord.event());
        assertEquals(event.getId(), raffleRecord.event().id());
        assertEquals(raffle.getMeetup_event_id(), raffleRecord.meetupId());
        assertNotNull(raffleRecord.prizes());
        assertEquals(2, raffleRecord.prizes().size());
    }

    @Test
    void testToRaffleRecordWithoutPrizes() {
        // Given
        MeetupEvent event = new MeetupEvent();
        event.setId(1L);
        event.setMeetupId("event123");
        event.setTitle("Test Event");

        Raffle raffle = new Raffle();
        raffle.setId(1L);
        raffle.setEvent(event);
        raffle.setMeetup_event_id(event.getMeetupId());
        raffle.setPrizes(Set.of());

        // When
        RaffleRecord raffleRecord = Mapper.toRaffleRecord(raffle, false);

        // Then
        assertEquals(raffle.getId(), raffleRecord.id());
        assertNotNull(raffleRecord.event());
        assertEquals(event.getId(), raffleRecord.event().id());
        assertEquals(raffle.getMeetup_event_id(), raffleRecord.meetupId());
        assertNotNull(raffleRecord.prizes());
        assertTrue(raffleRecord.prizes().isEmpty(), "Prizes should be empty when includePrizes is false");
    }

    @Test
    void testToSpeakerRecord() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Speaker speaker = new Speaker();
        speaker.setId(1L);
        speaker.setName("Jane Smith");
        speaker.setBio("Experienced Java developer");
        speaker.setProfilePicUrl("https://example.com/jane.jpg");
        speaker.setCompany("Tech Corp");
        speaker.setTitle("Senior Engineer");
        speaker.setLinkedinUrl("https://linkedin.com/in/janesmith");
        speaker.setTwitterHandle("@janesmith");
        speaker.setGithubHandle("janesmith");
        speaker.setWebsiteUrl("https://janesmith.com");
        speaker.setActive(true);
        speaker.setCreatedAt(now);
        speaker.setUpdatedAt(now);

        // When
        SpeakerRecord speakerRecord = Mapper.toSpeakerRecord(speaker);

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
    void testToSpeakerRecordNull() {
        // When
        SpeakerRecord speakerRecord = Mapper.toSpeakerRecord(null);

        // Then
        assertNull(speakerRecord);
    }

    @Test
    void testToSpeakerEntity() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        SpeakerRecord speakerRecord = new SpeakerRecord(
            1L, "John Doe", "Tech enthusiast", "https://example.com/john.jpg",
            "StartUp Inc", "CTO", "https://linkedin.com/in/johndoe",
            "@johndoe", "johndoe", "https://johndoe.com",
            true, now, now
        );

        // When
        Speaker speaker = Mapper.toSpeakerEntity(speakerRecord);

        // Then
        assertEquals(speakerRecord.id(), speaker.getId());
        assertEquals(speakerRecord.name(), speaker.getName());
        assertEquals(speakerRecord.bio(), speaker.getBio());
        assertEquals(speakerRecord.profilePicUrl(), speaker.getProfilePicUrl());
        assertEquals(speakerRecord.company(), speaker.getCompany());
        assertEquals(speakerRecord.title(), speaker.getTitle());
        assertEquals(speakerRecord.linkedinUrl(), speaker.getLinkedinUrl());
        assertEquals(speakerRecord.twitterHandle(), speaker.getTwitterHandle());
        assertEquals(speakerRecord.githubHandle(), speaker.getGithubHandle());
        assertEquals(speakerRecord.websiteUrl(), speaker.getWebsiteUrl());
        assertEquals(speakerRecord.active(), speaker.isActive());
        assertEquals(speakerRecord.createdAt(), speaker.getCreatedAt());
        assertEquals(speakerRecord.updatedAt(), speaker.getUpdatedAt());
    }

    @Test
    void testToSpeakerEntityNull() {
        // When
        Speaker speaker = Mapper.toSpeakerEntity(null);

        // Then
        assertNull(speaker);
    }

    @Test
    void testUpdateSpeakerEntity() {
        // Given
        LocalDateTime originalCreated = LocalDateTime.now().minusDays(1);
        LocalDateTime originalUpdated = LocalDateTime.now().minusHours(1);
        
        Speaker existingSpeaker = new Speaker();
        existingSpeaker.setId(1L);
        existingSpeaker.setName("Old Name");
        existingSpeaker.setBio("Old Bio");
        existingSpeaker.setActive(false);
        existingSpeaker.setCreatedAt(originalCreated);
        existingSpeaker.setUpdatedAt(originalUpdated);
        
        SpeakerRecord updatedRecord = new SpeakerRecord(
            1L, "New Name", "New Bio", "https://new.jpg",
            "New Company", "New Title", "https://linkedin.new",
            "@new", "newgithub", "https://new.com",
            true, originalCreated, LocalDateTime.now()
        );

        // When
        Speaker updated = Mapper.updateSpeakerEntity(existingSpeaker, updatedRecord);

        // Then
        assertEquals(existingSpeaker.getId(), updated.getId());
        assertEquals(updatedRecord.name(), updated.getName());
        assertEquals(updatedRecord.bio(), updated.getBio());
        assertEquals(updatedRecord.profilePicUrl(), updated.getProfilePicUrl());
        assertEquals(updatedRecord.company(), updated.getCompany());
        assertEquals(updatedRecord.title(), updated.getTitle());
        assertEquals(updatedRecord.active(), updated.isActive());
        assertEquals(originalCreated, updated.getCreatedAt()); // Should not change
    }

    @Test
    void testToTalkRecord() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        
        Speaker speaker1 = new Speaker();
        speaker1.setId(1L);
        speaker1.setName("Speaker 1");
        
        Speaker speaker2 = new Speaker();
        speaker2.setId(2L);
        speaker2.setName("Speaker 2");
        
        Talk talk = new Talk();
        talk.setId(1L);
        talk.setTitle("Introduction to Spring Boot");
        talk.setDescription("A comprehensive overview");
        talk.setDurationMinutes(45);
        talk.setOrderIndex(1);
        talk.setSpeakers(new HashSet<>(Arrays.asList(speaker1, speaker2)));
        talk.setCreatedAt(now);
        talk.setUpdatedAt(now);

        // When
        TalkRecord talkRecord = Mapper.toTalkRecord(talk);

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
    void testToTalkRecordNull() {
        // When
        TalkRecord talkRecord = Mapper.toTalkRecord(null);

        // Then
        assertNull(talkRecord);
    }

    @Test
    void testToTalkEntity() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        TalkRecord talkRecord = new TalkRecord(
            1L, "Microservices Architecture", "Building scalable systems",
            60, 2, Arrays.asList(1L, 2L), now, now
        );

        // When
        Talk talk = Mapper.toTalkEntity(talkRecord);

        // Then
        assertEquals(talkRecord.id(), talk.getId());
        assertEquals(talkRecord.title(), talk.getTitle());
        assertEquals(talkRecord.description(), talk.getDescription());
        assertEquals(talkRecord.durationMinutes(), talk.getDurationMinutes());
        assertEquals(talkRecord.orderIndex(), talk.getOrderIndex());
        assertEquals(talkRecord.createdAt(), talk.getCreatedAt());
        assertEquals(talkRecord.updatedAt(), talk.getUpdatedAt());
        // Note: Speakers are not set in toTalkEntity, they are handled separately
        assertTrue(talk.getSpeakers().isEmpty());
    }

    @Test
    void testToTalkEntityNull() {
        // When
        Talk talk = Mapper.toTalkEntity(null);

        // Then
        assertNull(talk);
    }

    @Test
    void testUpdateTalkEntity() {
        // Given
        LocalDateTime originalCreated = LocalDateTime.now().minusDays(1);
        
        Talk existingTalk = new Talk();
        existingTalk.setId(1L);
        existingTalk.setTitle("Old Title");
        existingTalk.setDescription("Old Description");
        existingTalk.setDurationMinutes(30);
        existingTalk.setOrderIndex(1);
        existingTalk.setCreatedAt(originalCreated);
        existingTalk.setUpdatedAt(originalCreated);
        
        TalkRecord updatedRecord = new TalkRecord(
            1L, "New Title", "New Description", 45, 2,
            Arrays.asList(1L), originalCreated, LocalDateTime.now()
        );

        // When
        Talk updated = Mapper.updateTalkEntity(existingTalk, updatedRecord);

        // Then
        assertEquals(existingTalk.getId(), updated.getId());
        assertEquals(updatedRecord.title(), updated.getTitle());
        assertEquals(updatedRecord.description(), updated.getDescription());
        assertEquals(updatedRecord.durationMinutes(), updated.getDurationMinutes());
        assertEquals(updatedRecord.orderIndex(), updated.getOrderIndex());
        assertEquals(originalCreated, updated.getCreatedAt()); // Should not change
    }
}