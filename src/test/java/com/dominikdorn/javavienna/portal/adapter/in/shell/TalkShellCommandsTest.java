package com.dominikdorn.javavienna.portal.adapter.in.shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord.ResourceType;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.AddTalkResourceUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.AssignSpeakersToTalkUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.CreateTalkUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DisplayTalkListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.GetTalkByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.GetTalkSpeakerBiosUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.RemoveTalkResourceUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.SetTalkSpeakerBioUseCase;

@ExtendWith(MockitoExtension.class)
class TalkShellCommandsTest {

  @Mock private DisplayTalkListUseCase displayTalkListUseCase;
  @Mock private GetTalkByIdUseCase getTalkByIdUseCase;
  @Mock private CreateTalkUseCase createTalkUseCase;
  @Mock private AssignSpeakersToTalkUseCase assignSpeakersToTalkUseCase;
  @Mock private AddTalkResourceUseCase addTalkResourceUseCase;
  @Mock private RemoveTalkResourceUseCase removeTalkResourceUseCase;
  @Mock private SetTalkSpeakerBioUseCase setTalkSpeakerBioUseCase;
  @Mock private GetTalkSpeakerBiosUseCase getTalkSpeakerBiosUseCase;

  private TalkShellCommands commands;

  private static final java.time.Clock clock = java.time.Clock.systemDefaultZone();

  @BeforeEach
  void setUp() {
    commands =
        new TalkShellCommands(
            displayTalkListUseCase,
            getTalkByIdUseCase,
            createTalkUseCase,
            assignSpeakersToTalkUseCase,
            addTalkResourceUseCase,
            removeTalkResourceUseCase,
            setTalkSpeakerBioUseCase,
            getTalkSpeakerBiosUseCase);
  }

  @Test
  void parseIdsHandlesWhitespaceAndBlanks() {
    assertThat(TalkShellCommands.parseIds("1, 2 ,3")).containsExactly(1L, 2L, 3L);
    assertThat(TalkShellCommands.parseIds("")).isEmpty();
    assertThat(TalkShellCommands.parseIds(null)).isEmpty();
  }

  @Test
  void talkCreateReportsNewId() {
    TalkRecord created =
        new TalkRecord(
            7L, "Intro", "desc", 60, 1, List.of(), "en", "en",
            LocalDateTime.now(), LocalDateTime.now(), List.of());
    when(createTalkUseCase.execute(any())).thenReturn(CreateTalkUseCase.Result.createSuccess(created));

    String out = commands.talkCreate(5L, "Intro", "desc");

    assertThat(out).contains("Created talk #7").contains("Intro");
  }

  @Test
  void talkCreateReportsError() {
    when(createTalkUseCase.execute(any()))
        .thenReturn(CreateTalkUseCase.Result.createFailure("Event not found"));

    String out = commands.talkCreate(5L, "Intro", null);

    assertThat(out).startsWith("ERROR:").contains("Event not found");
  }

  @Test
  void talkAddResourceReportsResourceId() {
    TalkResourceRecord saved =
        TalkResourceRecord.createNew(5L, ResourceType.SLIDES, "https://s", null, 0, clock)
            .withId(42L);
    when(addTalkResourceUseCase.execute(any()))
        .thenReturn(AddTalkResourceUseCase.Result.createSuccess(saved));

    String out = commands.talkAddResource(5L, ResourceType.SLIDES, "https://s", null);

    assertThat(out).contains("SLIDES").contains("#42").contains("talk #5");
  }

  @Test
  void talkAssignSpeakersRejectsEmptyList() {
    String out = commands.talkAssignSpeakers(5L, " , ");
    assertThat(out).startsWith("ERROR:");
  }
}
