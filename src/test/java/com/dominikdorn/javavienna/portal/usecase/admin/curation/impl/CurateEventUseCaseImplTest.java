package com.dominikdorn.javavienna.portal.usecase.admin.curation.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkSpeakerBioPort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.curation.CurateEventUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.curation.CurateEventUseCase.ResourceSpec;
import com.dominikdorn.javavienna.portal.usecase.admin.curation.CurateEventUseCase.SpeakerSpec;
import com.dominikdorn.javavienna.portal.usecase.admin.curation.CurateEventUseCase.TalkSpec;

@ExtendWith(MockitoExtension.class)
class CurateEventUseCaseImplTest {

  @Mock private EventDraftPort eventDraftPort;
  @Mock private TalkWritePort talkWritePort;
  @Mock private SpeakerWritePort speakerWritePort;
  @Mock private TalkSpeakerBioPort talkSpeakerBioPort;
  @Captor private ArgumentCaptor<TalkRecord> talkCaptor;

  private CurateEventUseCaseImpl useCase;

  private static final java.time.Clock clock = java.time.Clock.systemDefaultZone();

  @BeforeEach
  void setUp() {
    useCase =
        new CurateEventUseCaseImpl(
            eventDraftPort, talkWritePort, speakerWritePort, talkSpeakerBioPort, clock);
  }

  private EventDraftRecord event() {
    var e = new EventDraftRecord(
        5L, "Evt", "old prose", OffsetDateTime.parse("2025-01-01T18:00:00Z"), null,
        null, null, null, null, EventDraftRecord.EventDraftStatus.DRAFT, null, null, null,
        null, null, null, null, null, null, null, null, null, null, null, null, null, null,
        null, null, null, null, null, null, null, null, null, null, null, null, null, null);
    return e;
  }

  private SpeakerRecord speaker(Long id, String name) {
    return new SpeakerRecord(id, name, "bio", null, null, null, null, null, null, true,
        LocalDateTime.now(), LocalDateTime.now());
  }

  @Test
  void createsTalkFindsExistingSpeakerSetsBioAndCleansDescription() {
    when(eventDraftPort.getEventDraftById(5L)).thenReturn(Optional.of(event()));
    when(talkWritePort.findByEventId(5L)).thenReturn(List.of()); // no existing talks -> create
    when(speakerWritePort.findByName("Jane Dev")).thenReturn(Optional.of(speaker(9L, "Jane Dev")));
    when(talkWritePort.save(any(TalkRecord.class), eq(5L)))
        .thenAnswer(inv -> ((TalkRecord) inv.getArgument(0)).withId(100L));

    var req =
        new CurateEventUseCase.Request(
            5L,
            "cleaned prose",
            List.of(
                new TalkSpec(
                    "A Talk",
                    "abstract",
                    1,
                    List.of(new SpeakerSpec("Jane Dev", "jane", null, null, null, "per-talk bio")),
                    List.of(new ResourceSpec("SLIDES", "https://s", "Slides")))));

    var result = useCase.execute(req);

    assertThat(result.success()).isTrue();
    // description cleaned
    ArgumentCaptor<EventDraftRecord> ev = ArgumentCaptor.forClass(EventDraftRecord.class);
    verify(eventDraftPort).saveEventDraft(ev.capture());
    assertThat(ev.getValue().description()).isEqualTo("cleaned prose");
    // talk created with resources + speaker
    verify(talkWritePort).save(talkCaptor.capture(), eq(5L));
    assertThat(talkCaptor.getValue().speakerIds()).containsExactly(9L);
    assertThat(talkCaptor.getValue().resources()).hasSize(1);
    // existing speaker reused, not created
    verify(speakerWritePort, never()).save(any());
    // per-talk bio set
    verify(talkSpeakerBioPort).setBio(100L, 9L, "per-talk bio");
  }

  @Test
  void updatesExistingTalkMatchedByTitleAndCreatesMissingSpeaker() {
    TalkRecord existingTalk =
        new TalkRecord(77L, "A Talk", "old", 60, 1, List.of(), "en", "en",
            LocalDateTime.now(), LocalDateTime.now(), List.of());
    when(eventDraftPort.getEventDraftById(5L)).thenReturn(Optional.of(event()));
    when(talkWritePort.findByEventId(5L)).thenReturn(List.of(existingTalk));
    when(speakerWritePort.findByName("New Person")).thenReturn(Optional.empty());
    when(speakerWritePort.save(any())).thenReturn(speaker(42L, "New Person"));
    when(talkWritePort.update(any(TalkRecord.class), eq(5L)))
        .thenAnswer(inv -> inv.getArgument(0));

    var req =
        new CurateEventUseCase.Request(
            5L,
            null,
            List.of(
                new TalkSpec(
                    "a talk", // different case -> still matches existing
                    "new abstract",
                    1,
                    List.of(new SpeakerSpec("New Person", "np", null, null, null, "bio")),
                    List.of())));

    var result = useCase.execute(req);

    assertThat(result.success()).isTrue();
    verify(speakerWritePort).save(any()); // created missing speaker
    verify(talkWritePort).update(talkCaptor.capture(), eq(5L));
    assertThat(talkCaptor.getValue().id()).isEqualTo(77L); // updated in place, not duplicated
    assertThat(talkCaptor.getValue().description()).isEqualTo("new abstract");
    verify(talkWritePort, never()).save(any(), any());
    // description null -> not touched
    verify(eventDraftPort, never()).saveEventDraft(any());
  }

  @Test
  void failsWhenEventMissing() {
    when(eventDraftPort.getEventDraftById(5L)).thenReturn(Optional.empty());
    var result = useCase.execute(new CurateEventUseCase.Request(5L, null, List.of()));
    assertThat(result.success()).isFalse();
    assertThat(result.errorMessage()).contains("Event not found");
  }
}
