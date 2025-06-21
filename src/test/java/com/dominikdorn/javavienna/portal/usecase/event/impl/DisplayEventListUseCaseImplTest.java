package com.dominikdorn.javavienna.portal.usecase.event.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerPort;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.usecase.event.DisplayEventListUseCase;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventListViewData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisplayEventListUseCaseImplTest {

    @Mock
    private EventDraftPort eventDraftPort;
    
    @Mock
    private TalkPort talkPort;
    
    @Mock
    private SpeakerPort speakerPort;
    
    private DisplayEventListUseCaseImpl useCase;
    
    @BeforeEach
    void setUp() {
        useCase = new DisplayEventListUseCaseImpl(eventDraftPort, talkPort, speakerPort);
    }
    
    @Test
    void shouldHandleImmutableListFromEventDraftPort() {
        // Given
        OffsetDateTime past = OffsetDateTime.of(LocalDateTime.of(2023, 1, 1, 10, 0), ZoneOffset.UTC);
        OffsetDateTime future = OffsetDateTime.of(LocalDateTime.of(2025, 1, 1, 10, 0), ZoneOffset.UTC);
        
        EventDraftRecord pastEvent = createEvent(1L, "Past Event", past);
        EventDraftRecord futureEvent = createEvent(2L, "Future Event", future);
        
        // Return an immutable list (List.of() returns an immutable list)
        when(eventDraftPort.getPublishedEventDrafts()).thenReturn(List.of(futureEvent, pastEvent));
        
        // When & Then - should not throw UnsupportedOperationException
        assertThatNoException().isThrownBy(() -> {
            EventListViewData result = useCase.execute(new DisplayEventListUseCase.Input(DisplayEventListUseCase.FilterType.ALL));
            
            // Verify the results are sorted correctly
            assertThat(result.events()).hasSize(2);
            assertThat(result.events().get(0).title()).isEqualTo("Future Event");
            assertThat(result.events().get(1).title()).isEqualTo("Past Event");
        });
    }
    
    @Test
    void shouldSortUpcomingEventsOldestFirst() {
        // Given
        OffsetDateTime sooner = OffsetDateTime.now().plusDays(1);
        OffsetDateTime later = OffsetDateTime.now().plusDays(7);
        
        EventDraftRecord soonerEvent = createEvent(1L, "Sooner Event", sooner);
        EventDraftRecord laterEvent = createEvent(2L, "Later Event", later);
        
        // Return in wrong order
        when(eventDraftPort.getUpcomingEvents()).thenReturn(List.of(laterEvent, soonerEvent));
        
        // When
        EventListViewData result = useCase.execute(new DisplayEventListUseCase.Input(DisplayEventListUseCase.FilterType.UPCOMING));
        
        // Then
        assertThat(result.events()).hasSize(2);
        assertThat(result.events().get(0).title()).isEqualTo("Sooner Event");
        assertThat(result.events().get(1).title()).isEqualTo("Later Event");
    }
    
    @Test
    void shouldSortPastEventsNewestFirst() {
        // Given
        OffsetDateTime older = OffsetDateTime.now().minusDays(7);
        OffsetDateTime newer = OffsetDateTime.now().minusDays(1);
        
        EventDraftRecord olderEvent = createEvent(1L, "Older Event", older);
        EventDraftRecord newerEvent = createEvent(2L, "Newer Event", newer);
        
        // Return in wrong order
        when(eventDraftPort.getPastEvents()).thenReturn(List.of(olderEvent, newerEvent));
        
        // When
        EventListViewData result = useCase.execute(new DisplayEventListUseCase.Input(DisplayEventListUseCase.FilterType.PAST));
        
        // Then
        assertThat(result.events()).hasSize(2);
        assertThat(result.events().get(0).title()).isEqualTo("Newer Event");
        assertThat(result.events().get(1).title()).isEqualTo("Older Event");
    }
    
    @Test
    void shouldHandleEventsWithNullStartDateTime() {
        // Given
        EventDraftRecord nullDateEvent = createEvent(1L, "Null Date Event", null);
        EventDraftRecord validEvent = createEvent(2L, "Valid Event", OffsetDateTime.now());
        
        when(eventDraftPort.getPublishedEventDrafts()).thenReturn(List.of(nullDateEvent, validEvent));
        
        // When & Then - should not throw exception
        assertThatNoException().isThrownBy(() -> {
            EventListViewData result = useCase.execute(new DisplayEventListUseCase.Input(DisplayEventListUseCase.FilterType.ALL));
            assertThat(result.events()).hasSize(2);
        });
    }
    
    private EventDraftRecord createEvent(Long id, String title, OffsetDateTime startDateTime) {
        return new EventDraftRecord(
            id, title, "Description", startDateTime, "PT2H",
            null, null, null, null,
            EventDraftRecord.EventDraftStatus.PUBLISHED, "PUBLISHED", null, true,
            null, List.of(), List.of(), List.of(),
            null, null, null,
            false, null, "EUR", null,
            null, null, null, false,
            OffsetDateTime.now(), OffsetDateTime.now(), null, null,
            null, EventDraftRecord.SyncStatus.NOT_SYNCED, null, null,
            false, null, List.of(),
            List.of(), List.of()
        );
    }
}