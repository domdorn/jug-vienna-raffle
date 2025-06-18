package com.dominikdorn.javavienna.portal.integration;

import com.dominikdorn.javavienna.portal.application.service.EventDraftService;
import com.dominikdorn.javavienna.portal.application.service.SpeakerService;
import com.dominikdorn.javavienna.portal.application.service.TalkService;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EventTalkSpeakerIntegrationTest {

    @Autowired
    private EventDraftService eventDraftService;

    @Autowired
    private SpeakerService speakerService;

    @Autowired
    private TalkService talkService;

    private EventDraftRecord testEvent;
    private SpeakerRecord speaker1;
    private SpeakerRecord speaker2;

    @BeforeEach
    void setUp() {
        // Create test speakers
        speaker1 = speakerService.save(
            SpeakerRecord.createNew(
                "Jane Smith",
                "Experienced Java developer and Spring Boot expert",
                "https://example.com/jane.jpg",
                "Tech Corp",
                "Senior Software Engineer"
            )
        );

        speaker2 = speakerService.save(
            SpeakerRecord.createNew(
                "John Doe",
                "Microservices architect and cloud native enthusiast",
                "https://example.com/john.jpg",
                "StartUp Inc",
                "CTO"
            )
        );

        // Create test event
        testEvent = eventDraftService.saveEventDraft(
            new EventDraftRecord(
                null,
                "JUG Vienna Spring Boot Workshop",
                "Learn Spring Boot from experts",
                OffsetDateTime.now().plusDays(30),
                "PT3H",
                null, null, null, null,
                EventDraftRecord.EventDraftStatus.DRAFT,
                "DRAFT", null, true,
                null, List.of(), List.of(), List.of(),
                null, null, null,
                false, null, "EUR", null,
                null, null, null, false,
                OffsetDateTime.now(), OffsetDateTime.now(),
                null, null,
                null, // meetupId
                EventDraftRecord.SyncStatus.NOT_SYNCED,
                null, // lastSyncedAt
                null, // token
                false, // prizesEnabled
                null, // raffleExecutedAt
                List.of(), // prizes
                List.of(), // talks
                List.of() // participants
            )
        );
    }

    @Test
    void testCreateEventWithMultipleTalks() {
        // Create talks for the event
        TalkRecord talk1 = talkService.save(
            TalkRecord.createNew(
                "Introduction to Spring Boot",
                "Getting started with Spring Boot basics",
                45,
                1,
                Arrays.asList(speaker1.id())
            ),
            testEvent.id()
        );

        TalkRecord talk2 = talkService.save(
            TalkRecord.createNew(
                "Microservices with Spring Boot",
                "Building microservices architecture",
                60,
                2,
                Arrays.asList(speaker2.id())
            ),
            testEvent.id()
        );

        TalkRecord talk3 = talkService.save(
            TalkRecord.createNew(
                "Panel Discussion",
                "Q&A with our experts",
                30,
                3,
                Arrays.asList(speaker1.id(), speaker2.id())
            ),
            testEvent.id()
        );

        // Verify talks were created
        List<TalkRecord> eventTalks = talkService.findByEventId(testEvent.id());
        assertEquals(3, eventTalks.size());
        
        // Verify ordering
        assertEquals("Introduction to Spring Boot", eventTalks.get(0).title());
        assertEquals("Microservices with Spring Boot", eventTalks.get(1).title());
        assertEquals("Panel Discussion", eventTalks.get(2).title());
        
        // Verify speakers
        assertEquals(1, eventTalks.get(0).speakerIds().size());
        assertEquals(1, eventTalks.get(1).speakerIds().size());
        assertEquals(2, eventTalks.get(2).speakerIds().size());
    }

    @Test
    void testFindTalksBySpeaker() {
        // Create multiple talks with the same speaker
        TalkRecord talk1 = talkService.save(
            TalkRecord.createNew(
                "Spring Boot Basics",
                "Introduction talk",
                45,
                1,
                Arrays.asList(speaker1.id())
            ),
            testEvent.id()
        );

        // Create another event
        EventDraftRecord anotherEvent = eventDraftService.saveEventDraft(
            new EventDraftRecord(
                null,
                "JUG Vienna Advanced Workshop",
                "Advanced topics",
                OffsetDateTime.now().plusDays(60),
                "PT2H",
                null, null, null, null,
                EventDraftRecord.EventDraftStatus.DRAFT,
                "DRAFT", null, true,
                null, List.of(), List.of(), List.of(),
                null, null, null,
                false, null, "EUR", null,
                null, null, null, false,
                OffsetDateTime.now(), OffsetDateTime.now(),
                null, null,
                null, // meetupId
                EventDraftRecord.SyncStatus.NOT_SYNCED,
                null, // lastSyncedAt
                null, // token
                false, // prizesEnabled
                null, // raffleExecutedAt
                List.of(), // prizes
                List.of(), // talks
                List.of() // participants
            )
        );

        TalkRecord talk2 = talkService.save(
            TalkRecord.createNew(
                "Advanced Spring Boot",
                "Deep dive into Spring Boot",
                60,
                1,
                Arrays.asList(speaker1.id())
            ),
            anotherEvent.id()
        );

        // Find all talks by speaker1
        List<TalkRecord> speaker1Talks = talkService.findBySpeakerId(speaker1.id());
        assertEquals(2, speaker1Talks.size());
        
        // Verify speaker2 has no talks yet
        List<TalkRecord> speaker2Talks = talkService.findBySpeakerId(speaker2.id());
        assertTrue(speaker2Talks.isEmpty());
    }

    @Test
    void testUpdateTalkSpeakers() {
        // Create a talk with one speaker
        TalkRecord talk = talkService.save(
            TalkRecord.createNew(
                "Dynamic Talk",
                "This talk will change speakers",
                45,
                1,
                Arrays.asList(speaker1.id())
            ),
            testEvent.id()
        );

        // Verify initial speaker
        assertEquals(1, talk.speakerIds().size());
        assertTrue(talk.speakerIds().contains(speaker1.id()));

        // Update to have both speakers
        TalkRecord updatedTalk = talkService.updateSpeakers(
            talk.id(),
            Arrays.asList(speaker1.id(), speaker2.id())
        );

        // Verify both speakers are now assigned
        assertEquals(2, updatedTalk.speakerIds().size());
        assertTrue(updatedTalk.speakerIds().contains(speaker1.id()));
        assertTrue(updatedTalk.speakerIds().contains(speaker2.id()));

        // Update to only speaker2
        TalkRecord finalTalk = talkService.updateSpeakers(
            talk.id(),
            Arrays.asList(speaker2.id())
        );

        // Verify only speaker2 remains
        assertEquals(1, finalTalk.speakerIds().size());
        assertTrue(finalTalk.speakerIds().contains(speaker2.id()));
    }

    @Test
    void testReorderTalks() {
        // Create three talks
        TalkRecord talk1 = talkService.save(
            TalkRecord.createNew("First Talk", "Description", 30, null, Arrays.asList(speaker1.id())),
            testEvent.id()
        );
        TalkRecord talk2 = talkService.save(
            TalkRecord.createNew("Second Talk", "Description", 30, null, Arrays.asList(speaker2.id())),
            testEvent.id()
        );
        TalkRecord talk3 = talkService.save(
            TalkRecord.createNew("Third Talk", "Description", 30, null, Arrays.asList(speaker1.id())),
            testEvent.id()
        );

        // Verify initial order
        List<TalkRecord> initialOrder = talkService.findByEventId(testEvent.id());
        assertEquals("First Talk", initialOrder.get(0).title());
        assertEquals("Second Talk", initialOrder.get(1).title());
        assertEquals("Third Talk", initialOrder.get(2).title());

        // Reorder talks: 3, 1, 2
        talkService.reorderTalks(
            testEvent.id(),
            Arrays.asList(talk3.id(), talk1.id(), talk2.id())
        );

        // Verify new order
        List<TalkRecord> newOrder = talkService.findByEventId(testEvent.id());
        assertEquals("Third Talk", newOrder.get(0).title());
        assertEquals("First Talk", newOrder.get(1).title());
        assertEquals("Second Talk", newOrder.get(2).title());
    }

    @Test
    void testDeleteTalk() {
        // Create a talk
        TalkRecord talk = talkService.save(
            TalkRecord.createNew(
                "Temporary Talk",
                "This will be deleted",
                30,
                1,
                Arrays.asList(speaker1.id())
            ),
            testEvent.id()
        );

        // Verify it exists
        assertTrue(talkService.findById(talk.id()).isPresent());

        // Delete the talk
        talkService.deleteById(talk.id());

        // Verify it's gone
        assertFalse(talkService.findById(talk.id()).isPresent());
        
        // Verify the speaker still exists
        assertTrue(speakerService.findById(speaker1.id()).isPresent());
    }

    @Test
    void testDeactivateSpeaker() {
        // Create a talk with the speaker
        TalkRecord talk = talkService.save(
            TalkRecord.createNew(
                "Talk with Active Speaker",
                "Description",
                45,
                1,
                Arrays.asList(speaker1.id())
            ),
            testEvent.id()
        );

        // Deactivate the speaker
        SpeakerRecord deactivated = speakerService.deactivate(speaker1.id());

        // Verify speaker is deactivated
        assertFalse(deactivated.active());
        
        // Verify talk still exists and references the speaker
        TalkRecord retrievedTalk = talkService.findById(talk.id()).orElseThrow();
        assertTrue(retrievedTalk.speakerIds().contains(speaker1.id()));
        
        // Verify deactivated speaker doesn't appear in active speaker list
        List<SpeakerRecord> activeSpeakers = speakerService.findAllActive();
        assertFalse(activeSpeakers.stream().anyMatch(s -> s.id().equals(speaker1.id())));
    }

    @Test
    void testSearchSpeakers() {
        // Search by name
        List<SpeakerRecord> janeResults = speakerService.searchActive("Jane");
        assertEquals(1, janeResults.size());
        assertEquals("Jane Smith", janeResults.get(0).name());

        // Search by company
        List<SpeakerRecord> techCorpResults = speakerService.searchActive("Tech Corp");
        assertEquals(1, techCorpResults.size());
        assertEquals("Tech Corp", techCorpResults.get(0).company());

        // Search by bio content
        List<SpeakerRecord> microservicesResults = speakerService.searchActive("Microservices");
        assertEquals(1, microservicesResults.size());
        assertEquals("John Doe", microservicesResults.get(0).name());
    }

    @Test
    void testSpeakerNameUniqueness() {
        // Try to create a speaker with the same name
        assertThrows(Exception.class, () -> {
            speakerService.save(
                SpeakerRecord.createNew(
                    "Jane Smith", // Same name as speaker1
                    "Different bio",
                    "https://example.com/jane2.jpg",
                    "Another Company",
                    "Developer"
                )
            );
        });

        // Verify we can check for name existence
        assertTrue(speakerService.existsByNameAndNotId("Jane Smith", 999L));
        assertFalse(speakerService.existsByNameAndNotId("Jane Smith", speaker1.id()));
        assertFalse(speakerService.existsByNameAndNotId("Non Existent", null));
    }
}