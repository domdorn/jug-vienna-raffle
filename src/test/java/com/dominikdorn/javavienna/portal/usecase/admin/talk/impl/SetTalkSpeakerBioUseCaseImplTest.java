package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.TalkSpeakerBioPort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.SetTalkSpeakerBioUseCase;

@ExtendWith(MockitoExtension.class)
class SetTalkSpeakerBioUseCaseImplTest {

  @Mock private TalkWritePort talkWritePort;
  @Mock private TalkSpeakerBioPort talkSpeakerBioPort;

  private SetTalkSpeakerBioUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase = new SetTalkSpeakerBioUseCaseImpl(talkWritePort, talkSpeakerBioPort);
  }

  private TalkRecord talk() {
    return new TalkRecord(
        1L, "t", "d", 60, 1, List.of(5L), "en", "en",
        LocalDateTime.now(), LocalDateTime.now(), List.of());
  }

  @Test
  void setsBioWhenSpeakerAssigned() {
    when(talkWritePort.findById(1L)).thenReturn(Optional.of(talk()));
    when(talkWritePort.getSpeakerIds(1L)).thenReturn(List.of(5L));

    var result = useCase.execute(new SetTalkSpeakerBioUseCase.Input(1L, 5L, "  per-talk bio  "));

    assertThat(result.success()).isTrue();
    assertThat(result.cleared()).isFalse();
    verify(talkSpeakerBioPort).setBio(1L, 5L, "per-talk bio");
  }

  @Test
  void clearsBioWhenBioBlank() {
    when(talkWritePort.findById(1L)).thenReturn(Optional.of(talk()));
    when(talkWritePort.getSpeakerIds(1L)).thenReturn(List.of(5L));

    var result = useCase.execute(new SetTalkSpeakerBioUseCase.Input(1L, 5L, "   "));

    assertThat(result.success()).isTrue();
    assertThat(result.cleared()).isTrue();
    verify(talkSpeakerBioPort).clearBio(1L, 5L);
    verify(talkSpeakerBioPort, never()).setBio(org.mockito.ArgumentMatchers.anyLong(),
        org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyString());
  }

  @Test
  void failsWhenSpeakerNotAssignedToTalk() {
    when(talkWritePort.findById(1L)).thenReturn(Optional.of(talk()));
    when(talkWritePort.getSpeakerIds(1L)).thenReturn(List.of(9L));

    var result = useCase.execute(new SetTalkSpeakerBioUseCase.Input(1L, 5L, "bio"));

    assertThat(result.success()).isFalse();
    assertThat(result.errorMessage()).contains("not assigned");
    verify(talkSpeakerBioPort, never()).setBio(org.mockito.ArgumentMatchers.anyLong(),
        org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyString());
  }

  @Test
  void failsWhenTalkMissing() {
    when(talkWritePort.findById(1L)).thenReturn(Optional.empty());

    var result = useCase.execute(new SetTalkSpeakerBioUseCase.Input(1L, 5L, "bio"));

    assertThat(result.success()).isFalse();
    assertThat(result.errorMessage()).contains("Talk not found");
  }
}
