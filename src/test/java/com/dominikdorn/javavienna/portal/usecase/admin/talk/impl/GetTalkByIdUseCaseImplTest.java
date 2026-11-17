package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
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
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;

@ExtendWith(MockitoExtension.class)
class GetTalkByIdUseCaseImplTest {

  @Mock private TalkWritePort talkWritePort;

  private GetTalkByIdUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase = new GetTalkByIdUseCaseImpl(talkWritePort);
  }

  @Test
  void returnsTalkFromPort() {
    TalkRecord talk =
        new TalkRecord(
            1L, "t", "d", 60, 1, List.of(), "en", "en",
            LocalDateTime.now(), LocalDateTime.now(), List.of());
    when(talkWritePort.findById(1L)).thenReturn(Optional.of(talk));

    assertThat(useCase.execute(1L)).containsSame(talk);
  }

  @Test
  void returnsEmptyForNullIdWithoutHittingPort() {
    assertThat(useCase.execute(null)).isEmpty();
    verifyNoInteractions(talkWritePort);
  }
}
