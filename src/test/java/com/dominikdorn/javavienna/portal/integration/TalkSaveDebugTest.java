package com.dominikdorn.javavienna.portal.integration;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Event;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Speaker;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Talk;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.EventRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.TalkRepository;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.config.IntegrationTestConfiguration;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Import(IntegrationTestConfiguration.class)
@Transactional
public class TalkSaveDebugTest {

    @Autowired
    private TalkPort talkPort;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SpeakerRepository speakerRepository;

    @Autowired
    private TalkRepository talkRepository;

    @Test
    void testSaveTalkWithoutSpeakers() {
        // Create an event
        Event event = new Event();
        event.setTitle("Test Event");
        event.setDescription("Test Description");
        event.setStartDateTime(OffsetDateTime.now().plusDays(7));
        event.setStatus(EventDraftRecord.EventDraftStatus.DRAFT);
        event = eventRepository.save(event);

        // Create a talk without speakers
        TalkRecord talkRecord = TalkRecord.createNew(
            "Test Talk",
            "Talk about testing",
            45,
            1,
            List.of() // No speakers
        );

        // Save the talk
        TalkRecord savedTalk = talkPort.save(talkRecord, event.getId());

        // Verify
        assertThat(savedTalk).isNotNull();
        assertThat(savedTalk.id()).isNotNull();
        assertThat(savedTalk.title()).isEqualTo("Test Talk");
        assertThat(savedTalk.description()).isEqualTo("Talk about testing");
        assertThat(savedTalk.durationMinutes()).isEqualTo(45);
        assertThat(savedTalk.orderIndex()).isEqualTo(1);

        // Verify in database
        List<TalkRecord> talks = talkPort.findByEventId(event.getId());
        assertThat(talks).hasSize(1);
        assertThat(talks.get(0).title()).isEqualTo("Test Talk");
    }

    @Test
    void testSaveTalkWithSpeakers() {
        // Create an event
        Event event = new Event();
        event.setTitle("Test Event");
        event.setDescription("Test Description");
        event.setStartDateTime(OffsetDateTime.now().plusDays(7));
        event.setStatus(EventDraftRecord.EventDraftStatus.DRAFT);
        event = eventRepository.save(event);

        // Create a speaker
        Speaker speaker = new Speaker();
        speaker.setName("Test Speaker");
        speaker.setActive(true);
        speaker = speakerRepository.save(speaker);

        // Create a talk with speaker
        TalkRecord talkRecord = TalkRecord.createNew(
            "Test Talk with Speaker",
            "Talk about testing with a speaker",
            60,
            1,
            List.of(speaker.getId())
        );

        // Save the talk
        TalkRecord savedTalk = talkPort.save(talkRecord, event.getId());

        // Verify
        assertThat(savedTalk).isNotNull();
        assertThat(savedTalk.id()).isNotNull();
        assertThat(savedTalk.speakerIds()).hasSize(1);
        assertThat(savedTalk.speakerIds()).contains(speaker.getId());

        // Verify in database
        Talk talkEntity = talkRepository.findById(savedTalk.id()).orElseThrow();
        assertThat(talkEntity.getSpeakers()).hasSize(1);
        assertThat(talkEntity.getSpeakers()).extracting("id").contains(speaker.getId());
    }

    @Test
    void testUpdateTalk() {
        // Create an event
        Event event = new Event();
        event.setTitle("Test Event");
        event.setDescription("Test Description");
        event.setStartDateTime(OffsetDateTime.now().plusDays(7));
        event.setStatus(EventDraftRecord.EventDraftStatus.DRAFT);
        event = eventRepository.save(event);

        // Create and save initial talk
        TalkRecord talkRecord = TalkRecord.createNew(
            "Initial Title",
            "Initial Description",
            30,
            1,
            List.of()
        );
        TalkRecord savedTalk = talkPort.save(talkRecord, event.getId());

        // Update the talk
        TalkRecord updatedTalkRecord = new TalkRecord(
            savedTalk.id(),
            "Updated Title",
            "Updated Description",
            45,
            1,
            List.of(),
            null,
            null,
            null,
            "en",
            "en",
            savedTalk.createdAt(),
            savedTalk.updatedAt()
        );
        TalkRecord updatedTalk = talkPort.save(updatedTalkRecord, event.getId());

        // Verify update
        assertThat(updatedTalk.id()).isEqualTo(savedTalk.id());
        assertThat(updatedTalk.title()).isEqualTo("Updated Title");
        assertThat(updatedTalk.description()).isEqualTo("Updated Description");
        assertThat(updatedTalk.durationMinutes()).isEqualTo(45);
    }
}