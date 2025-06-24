package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DisplayTalkListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.dto.TalkListAdminViewData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DisplayTalkListUseCaseImplTest {

    @Mock
    private TalkWritePort talkWritePort;
    
    @Mock
    private EventDraftPort eventDraftPort;
    
    @Mock
    private SpeakerWritePort speakerWritePort;
    
    private DisplayTalkListUseCaseImpl useCase;
    
    @BeforeEach
    void setUp() {
        useCase = new DisplayTalkListUseCaseImpl(talkWritePort, eventDraftPort, speakerWritePort);
    }
    
    @Test
    void shouldHandleImmutableListFromTalkPort() {
        // Given
        Long eventId = 1L;
        TalkRecord talk1 = createTalk(1L, "Talk B", 2);
        TalkRecord talk2 = createTalk(2L, "Talk A", 1);
        
        EventDraftRecord event = createEvent(eventId, "Test Event");
        
        // Return immutable lists
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.of(event));
        when(talkWritePort.findByEventId(eventId)).thenReturn(List.of(talk1, talk2));
        
        // When & Then - should not throw UnsupportedOperationException
        assertThatNoException().isThrownBy(() -> {
            TalkListAdminViewData result = useCase.execute(
                new DisplayTalkListUseCase.Input(eventId)
            );
            
            // Verify the talks are sorted by orderIndex
            assertThat(result.talks()).hasSize(2);
            assertThat(result.talks().get(0).title()).isEqualTo("Talk A");
            assertThat(result.talks().get(1).title()).isEqualTo("Talk B");
        });
    }
    
    @Test
    void shouldHandleNullEventId() {
        // When
        TalkListAdminViewData result = useCase.execute(
            new DisplayTalkListUseCase.Input(null)
        );
        
        // Then
        assertThat(result.eventId()).isNull();
        assertThat(result.eventTitle()).isEqualTo("No event specified");
        assertThat(result.talks()).isEmpty();
        assertThat(result.totalCount()).isEqualTo(0);
    }
    
    @Test
    void shouldHandleEventNotFound() {
        // Given
        Long eventId = 999L;
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.empty());
        when(talkWritePort.findByEventId(eventId)).thenReturn(List.of());
        
        // When
        TalkListAdminViewData result = useCase.execute(
            new DisplayTalkListUseCase.Input(eventId)
        );
        
        // Then
        assertThat(result.eventId()).isEqualTo(eventId);
        assertThat(result.eventTitle()).isEqualTo("Unknown Event");
        assertThat(result.talks()).isEmpty();
    }
    
    @Test
    void shouldLoadSpeakersForTalks() {
        // Given
        Long eventId = 1L;
        Long speakerId1 = 10L;
        Long speakerId2 = 20L;
        
        TalkRecord talk = createTalkWithSpeakers(1L, "Talk with Speakers", 1, List.of(speakerId1, speakerId2));
        SpeakerRecord speaker1 = createSpeaker(speakerId1, "Speaker One");
        SpeakerRecord speaker2 = createSpeaker(speakerId2, "Speaker Two");
        EventDraftRecord event = createEvent(eventId, "Test Event");
        
        when(eventDraftPort.findById(eventId)).thenReturn(Optional.of(event));
        when(talkWritePort.findByEventId(eventId)).thenReturn(List.of(talk));
        when(speakerWritePort.findByIds(anyList())).thenReturn(List.of(speaker1, speaker2));
        
        // When
        TalkListAdminViewData result = useCase.execute(
            new DisplayTalkListUseCase.Input(eventId)
        );
        
        // Then
        assertThat(result.talks()).hasSize(1);
        assertThat(result.talks().get(0).speakers()).hasSize(2);
        assertThat(result.talks().get(0).speakers())
            .extracting(SpeakerRecord::name)
            .containsExactlyInAnyOrder("Speaker One", "Speaker Two");
    }
    
    private TalkRecord createTalk(Long id, String title, int orderIndex) {
        return createTalkWithSpeakers(id, title, orderIndex, List.of());
    }
    
    private TalkRecord createTalkWithSpeakers(Long id, String title, int orderIndex, List<Long> speakerIds) {
        return new TalkRecord(
            id,
            title,
            "Description for " + title,
            60, // duration
            orderIndex,
            speakerIds,
            "en", // language
            "en", // language
            LocalDateTime.now(),
            LocalDateTime.now(),
            List.of() // resources
        );
    }
    
    private SpeakerRecord createSpeaker(Long id, String name) {
        return new SpeakerRecord(
            id,
            name,
            null, // bio
            null, // profilePicUrl
            null, // profileImageUuid
            null, // linkedinUrl
            null, // twitterHandle
            null, // githubHandle
            null, // websiteUrl
            true, // active
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }
    
    private EventDraftRecord createEvent(Long id, String title) {
        return new EventDraftRecord(
            id, title, "Description", OffsetDateTime.now(), "PT2H",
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