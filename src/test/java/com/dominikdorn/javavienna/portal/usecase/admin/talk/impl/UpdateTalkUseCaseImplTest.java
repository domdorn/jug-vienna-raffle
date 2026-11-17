package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.UpdateTalkUseCase;

@ExtendWith(MockitoExtension.class)
class UpdateTalkUseCaseImplTest {

  @Mock private TalkWritePort talkWritePort;
  @Mock private SpeakerWritePort speakerWritePort;
  @Captor private ArgumentCaptor<TalkRecord> talkCaptor;

  private UpdateTalkUseCaseImpl useCase;

  private static final java.time.Clock clock = java.time.Clock.systemDefaultZone();

  @BeforeEach
  void setUp() {
    useCase = new UpdateTalkUseCaseImpl(talkWritePort, speakerWritePort, clock);
  }

  private TalkRecord existingTalk() {
    return new TalkRecord(
        1L,
        "Old title",
        "Old description",
        60,
        1,
        List.of(),
        "en",
        "en",
        LocalDateTime.now(),
        LocalDateTime.now(),
        List.of());
  }

  @Test
  void shouldPersistResourcesProvidedInInput() {
    when(talkWritePort.findById(1L)).thenReturn(Optional.of(existingTalk()));
    when(talkWritePort.findEventIdForTalk(1L)).thenReturn(5L);
    when(talkWritePort.update(any(TalkRecord.class), eq(5L)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    List<TalkResourceRecord> resources =
        List.of(
            TalkResourceRecord.createNew(
                1L,
                TalkResourceRecord.ResourceType.SLIDES,
                "https://slides.example/deck",
                null,
                0,
                clock));

    var result =
        useCase.execute(
            new UpdateTalkUseCase.Input(1L, "New title", "New description", List.of(), resources));

    assertThat(result.success()).isTrue();
    org.mockito.Mockito.verify(talkWritePort).update(talkCaptor.capture(), eq(5L));
    assertThat(talkCaptor.getValue().resources()).isEqualTo(resources);
  }

  @Test
  void shouldKeepExistingResourcesWhenInputResourcesNull() {
    when(talkWritePort.findById(1L)).thenReturn(Optional.of(existingTalk()));
    when(talkWritePort.findEventIdForTalk(1L)).thenReturn(5L);
    when(talkWritePort.update(any(TalkRecord.class), eq(5L)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    var result =
        useCase.execute(
            new UpdateTalkUseCase.Input(1L, "New title", "New description", List.of(), null));

    assertThat(result.success()).isTrue();
    org.mockito.Mockito.verify(talkWritePort).update(talkCaptor.capture(), eq(5L));
    assertThat(talkCaptor.getValue().resources()).isEmpty();
  }
}
