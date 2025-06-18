package com.vaadin.demo.application.application.service;

import com.vaadin.demo.application.application.port.out.EventDraftPort;
import com.vaadin.demo.application.application.port.out.MeetupApiPort;
import com.vaadin.demo.application.application.port.out.MeetupApiPort.MeetupApiException;
import com.vaadin.demo.application.application.port.out.SpeakerPort;
import com.vaadin.demo.application.application.port.out.TalkPort;
import com.vaadin.demo.application.domain.model.EventDraftRecord;
import com.vaadin.demo.application.domain.model.SpeakerRecord;
import com.vaadin.demo.application.domain.model.TalkRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MeetupService Tests")
class MeetupServiceTest {

    @Mock
    private EventDraftPort eventDraftPort;
    
    @Mock
    private TalkPort talkPort;
    
    @Mock
    private SpeakerPort speakerPort;
    
    @Mock
    private MeetupApiPort meetupApiPort;
    
    @Mock
    private MeetupDescriptionGenerator descriptionGenerator;
    
    private MeetupService meetupService;
    
    @BeforeEach
    void setUp() {
        meetupService = new MeetupService(
            eventDraftPort,
            talkPort,
            speakerPort,
            meetupApiPort,
            descriptionGenerator
        );
    }
    
    @Test
    @DisplayName("Should successfully publish event to Meetup")
    void testPublishToMeetupSuccess() throws Exception {
        // Given
        Long eventId = 1L;
        OffsetDateTime futureDate = OffsetDateTime.now().plusDays(7);
        EventDraftRecord event = createTestEvent(eventId, EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH, futureDate);
        
        List<TalkRecord> talks = List.of(
            TalkRecord.createNew("Test Talk", "Description", 30, 1, List.of(1L))
        );
        
        SpeakerRecord speaker = SpeakerRecord.createNew(
            "John Doe", "Bio", "https://example.com/pic.jpg", "Company", "Title"
        );
        
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.of(event));
        when(talkPort.findByEventId(eventId)).thenReturn(talks);
        when(speakerPort.findById(1L)).thenReturn(Optional.of(speaker));
        when(descriptionGenerator.generateDescription(any(), any(), any())).thenReturn("Generated description");
        when(meetupApiPort.createEvent(any(), any())).thenReturn("meetup123");
        when(meetupApiPort.getEventUrl("meetup123")).thenReturn("https://meetup.com/event/meetup123");
        
        // When
        meetupService.publishToMeetup(eventId);
        
        // Then
        ArgumentCaptor<EventDraftRecord> eventCaptor = ArgumentCaptor.forClass(EventDraftRecord.class);
        verify(eventDraftPort).saveEventDraft(eventCaptor.capture());
        
        EventDraftRecord savedEvent = eventCaptor.getValue();
        assertThat(savedEvent.status()).isEqualTo(EventDraftRecord.EventDraftStatus.PUBLISHED);
        assertThat(savedEvent.meetupEventId()).isEqualTo("meetup123");
        assertThat(savedEvent.meetupEventUrl()).isEqualTo("https://meetup.com/event/meetup123");
    }
    
    @Test
    @DisplayName("Should throw exception when event not found")
    void testPublishToMeetupEventNotFound() {
        // Given
        Long eventId = 999L;
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.empty());
        
        // When/Then
        assertThatThrownBy(() -> meetupService.publishToMeetup(eventId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Event not found: 999");
    }
    
    @Test
    @DisplayName("Should throw exception when event is not ready to publish")
    void testPublishToMeetupWrongStatus() {
        // Given
        Long eventId = 1L;
        EventDraftRecord event = createTestEvent(eventId, EventDraftRecord.EventDraftStatus.DRAFT, OffsetDateTime.now().plusDays(7));
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.of(event));
        
        // When/Then
        assertThatThrownBy(() -> meetupService.publishToMeetup(eventId))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Event is not ready to publish. Current status: DRAFT");
    }
    
    @Test
    @DisplayName("Should validate required fields before publishing")
    void testPublishToMeetupValidation() {
        // Given
        Long eventId = 1L;
        EventDraftRecord event = new EventDraftRecord(
            eventId, "", "Description", OffsetDateTime.now().plusDays(7), "PT2H",
            null, null, null, null, EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH,
            "PUBLISHED", null, true, null, List.of(), List.of(), List.of(),
            null, null, null, false, null, null, null, null, null, null, false,
            OffsetDateTime.now(), OffsetDateTime.now(), null, null,
            null, EventDraftRecord.SyncStatus.NOT_SYNCED, null, null,
            false, null, List.of(), List.of(), List.of()
        );
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.of(event));
        
        // When/Then
        assertThatThrownBy(() -> meetupService.publishToMeetup(eventId))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Event title is required");
    }
    
    @Test
    @DisplayName("Should mark event as failed when Meetup API fails")
    void testPublishToMeetupApiFailure() throws Exception {
        // Given
        Long eventId = 1L;
        EventDraftRecord event = createTestEvent(eventId, EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH, OffsetDateTime.now().plusDays(7));
        
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.of(event));
        when(talkPort.findByEventId(eventId)).thenReturn(List.of());
        when(descriptionGenerator.generateDescription(any(), any(), any())).thenReturn("Description");
        when(meetupApiPort.createEvent(any(), any())).thenThrow(new MeetupApiException("API Error"));
        
        // When/Then
        assertThatThrownBy(() -> meetupService.publishToMeetup(eventId))
            .isInstanceOf(MeetupApiException.class)
            .hasMessageContaining("Failed to publish event to Meetup");
        
        // Verify event was marked as failed
        ArgumentCaptor<EventDraftRecord> eventCaptor = ArgumentCaptor.forClass(EventDraftRecord.class);
        verify(eventDraftPort).saveEventDraft(eventCaptor.capture());
        
        EventDraftRecord savedEvent = eventCaptor.getValue();
        assertThat(savedEvent.status()).isEqualTo(EventDraftRecord.EventDraftStatus.PUBLISH_FAILED);
    }
    
    @Test
    @DisplayName("Should successfully sync event with Meetup")
    void testSyncWithMeetupSuccess() throws Exception {
        // Given
        Long eventId = 1L;
        EventDraftRecord event = createTestEvent(eventId, EventDraftRecord.EventDraftStatus.PUBLISHED, OffsetDateTime.now().plusDays(7));
        event = new EventDraftRecord(
            event.id(), event.title(), event.description(), event.startDateTime(), event.duration(),
            event.venueId(), event.howToFindUs(), event.latitude(), event.longitude(), event.status(),
            event.publishStatus(), event.question(), event.selfRsvp(), event.featuredPhotoId(),
            event.eventHosts(), event.topics(), event.attributes(), event.speakerName(),
            event.speakerBio(), event.speakerCompany(), event.isPaidEvent(), event.feeAmount(),
            event.feeCurrency(), event.feeDescription(), event.rsvpOpenTime(), event.rsvpCloseTime(),
            event.guestLimit(), event.allowGuests(), event.createdAt(), event.updatedAt(),
            "meetup123", "https://meetup.com/event/meetup123",
            "meetup123", // meetupId
            EventDraftRecord.SyncStatus.SYNCED,
            OffsetDateTime.now(), // lastSyncedAt
            event.token(),
            event.prizesEnabled(),
            event.raffleExecutedAt(),
            event.prizes(),
            event.talks(),
            event.participants()
        );
        
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.of(event));
        when(talkPort.findByEventId(eventId)).thenReturn(List.of());
        when(descriptionGenerator.generateDescription(any(), any(), any())).thenReturn("Updated description");
        
        // When
        meetupService.syncWithMeetup(eventId);
        
        // Then
        verify(meetupApiPort).updateEvent(eq("meetup123"), any(EventDraftRecord.class), eq("Updated description"));
        verify(eventDraftPort).saveEventDraft(any(EventDraftRecord.class));
    }
    
    @Test
    @DisplayName("Should throw exception when syncing unpublished event")
    void testSyncWithMeetupUnpublished() {
        // Given
        Long eventId = 1L;
        EventDraftRecord event = createTestEvent(eventId, EventDraftRecord.EventDraftStatus.DRAFT, OffsetDateTime.now().plusDays(7));
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.of(event));
        
        // When/Then
        assertThatThrownBy(() -> meetupService.syncWithMeetup(eventId))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Event is not published to Meetup");
    }
    
    @Test
    @DisplayName("Should reject past event dates")
    void testPublishToMeetupPastDate() {
        // Given
        Long eventId = 1L;
        OffsetDateTime pastDate = OffsetDateTime.now().minusDays(1);
        EventDraftRecord event = createTestEvent(eventId, EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH, pastDate);
        
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.of(event));
        
        // When/Then
        assertThatThrownBy(() -> meetupService.publishToMeetup(eventId))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Event start date/time must be in the future");
    }
    
    private EventDraftRecord createTestEvent(Long id, EventDraftRecord.EventDraftStatus status, OffsetDateTime startDateTime) {
        return new EventDraftRecord(
            id,
            "Test Event",
            "Test Description",
            startDateTime,
            "PT2H",
            "online",
            "https://zoom.us/test",
            null,
            null,
            status,
            "PUBLISHED",
            null,
            true,
            null,
            List.of(),
            List.of(),
            List.of(),
            null,
            null,
            null,
            false,
            null,
            null,
            null,
            null,
            null,
            null,
            false,
            OffsetDateTime.now(),
            OffsetDateTime.now(),
            null,
            null,
            null, // meetupId
            EventDraftRecord.SyncStatus.NOT_SYNCED,
            null, // lastSyncedAt
            null, // token
            false, // prizesEnabled
            null, // raffleExecutedAt
            List.of(), // prizes
            List.of(), // talks
            List.of() // participants
        );
    }
}