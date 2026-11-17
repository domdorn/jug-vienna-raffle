package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkSpeakerBioPort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;

@ExtendWith(MockitoExtension.class)
class GetTalkSpeakerBiosUseCaseImplTest {

  @Mock private TalkWritePort talkWritePort;
  @Mock private SpeakerWritePort speakerWritePort;
  @Mock private TalkSpeakerBioPort talkSpeakerBioPort;

  private GetTalkSpeakerBiosUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase = new GetTalkSpeakerBiosUseCaseImpl(talkWritePort, speakerWritePort, talkSpeakerBioPort);
  }

  private SpeakerRecord speaker(Long id, String name, String bio) {
    return new SpeakerRecord(
        id, name, bio, null, null, null, null, null, null, true,
        LocalDateTime.now(), LocalDateTime.now());
  }

  @Test
  void usesOverrideWhereSetAndDefaultOtherwise() {
    when(talkWritePort.getSpeakerIds(1L)).thenReturn(List.of(5L, 6L));
    when(talkSpeakerBioPort.getBios(1L)).thenReturn(Map.of(5L, "per-talk bio for 5"));
    when(speakerWritePort.findByIds(List.of(5L, 6L)))
        .thenReturn(List.of(speaker(5L, "Five", "default 5"), speaker(6L, "Six", "default 6")));

    var result = useCase.execute(1L);

    assertThat(result).hasSize(2);
    var five = result.stream().filter(b -> b.speakerId() == 5L).findFirst().orElseThrow();
    var six = result.stream().filter(b -> b.speakerId() == 6L).findFirst().orElseThrow();
    assertThat(five.overridden()).isTrue();
    assertThat(five.effectiveBio()).isEqualTo("per-talk bio for 5");
    assertThat(six.overridden()).isFalse();
    assertThat(six.effectiveBio()).isEqualTo("default 6");
  }

  @Test
  void emptyWhenNoSpeakers() {
    when(talkWritePort.getSpeakerIds(1L)).thenReturn(List.of());
    assertThat(useCase.execute(1L)).isEmpty();
  }
}
