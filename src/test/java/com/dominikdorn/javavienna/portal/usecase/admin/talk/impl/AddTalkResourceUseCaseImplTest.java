package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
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
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord.ResourceType;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.AddTalkResourceUseCase;

@ExtendWith(MockitoExtension.class)
class AddTalkResourceUseCaseImplTest {

  @Mock private TalkWritePort talkWritePort;
  @Captor private ArgumentCaptor<TalkResourceRecord> resourceCaptor;

  private AddTalkResourceUseCaseImpl useCase;

  private static final java.time.Clock clock = java.time.Clock.systemDefaultZone();

  @BeforeEach
  void setUp() {
    useCase = new AddTalkResourceUseCaseImpl(talkWritePort, clock);
  }

  private TalkRecord talkWithResources(List<TalkResourceRecord> resources) {
    return new TalkRecord(
        1L,
        "Talk",
        "desc",
        60,
        1,
        List.of(),
        "en",
        "en",
        LocalDateTime.now(),
        LocalDateTime.now(),
        resources);
  }

  @Test
  void shouldAddResourceWithNextOrderIndex() {
    TalkResourceRecord existing =
        TalkResourceRecord.createNew(1L, ResourceType.SLIDES, "https://s", null, 0, clock);
    when(talkWritePort.findById(1L)).thenReturn(Optional.of(talkWithResources(List.of(existing))));
    when(talkWritePort.addResource(eq(1L), any(TalkResourceRecord.class)))
        .thenAnswer(inv -> ((TalkResourceRecord) inv.getArgument(1)).withId(99L));

    var result =
        useCase.execute(
            new AddTalkResourceUseCase.Input(1L, ResourceType.VIDEO, "https://video", "Recording"));

    assertThat(result.success()).isTrue();
    assertThat(result.resource().id()).isEqualTo(99L);
    org.mockito.Mockito.verify(talkWritePort).addResource(eq(1L), resourceCaptor.capture());
    assertThat(resourceCaptor.getValue().resourceType()).isEqualTo(ResourceType.VIDEO);
    assertThat(resourceCaptor.getValue().url()).isEqualTo("https://video");
    assertThat(resourceCaptor.getValue().orderIndex()).isEqualTo(1);
  }

  @Test
  void shouldFailWhenTalkNotFound() {
    when(talkWritePort.findById(1L)).thenReturn(Optional.empty());

    var result =
        useCase.execute(new AddTalkResourceUseCase.Input(1L, ResourceType.CODE, "https://repo", null));

    assertThat(result.success()).isFalse();
    assertThat(result.errorMessage()).contains("Talk not found");
  }

  @Test
  void shouldFailWhenUrlBlank() {
    var result =
        useCase.execute(new AddTalkResourceUseCase.Input(1L, ResourceType.CODE, "  ", null));

    assertThat(result.success()).isFalse();
    verifyNoInteractions(talkWritePort);
  }
}
