package com.dominikdorn.javavienna.portal.adapter.in.shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.CreateSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.DisplaySpeakerListAdminUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.UpdateSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetSpeakerByIdUseCase;

@ExtendWith(MockitoExtension.class)
class SpeakerShellCommandsTest {

  @Mock private DisplaySpeakerListAdminUseCase displaySpeakerListAdminUseCase;
  @Mock private CreateSpeakerUseCase createSpeakerUseCase;
  @Mock private UpdateSpeakerUseCase updateSpeakerUseCase;
  @Mock private GetSpeakerByIdUseCase getSpeakerByIdUseCase;
  @Captor private ArgumentCaptor<UpdateSpeakerUseCase.Input> updateCaptor;

  private SpeakerShellCommands commands;

  @BeforeEach
  void setUp() {
    commands =
        new SpeakerShellCommands(
            displaySpeakerListAdminUseCase,
            createSpeakerUseCase,
            updateSpeakerUseCase,
            getSpeakerByIdUseCase);
  }

  private SpeakerRecord existing() {
    return new SpeakerRecord(
        3L,
        "Jane Dev",
        "bio",
        null,
        null,
        "https://linkedin/old",
        "oldtwitter",
        "oldgithub",
        "https://old.example",
        true,
        LocalDateTime.now(),
        LocalDateTime.now());
  }

  @Test
  void setSocialsOverridesOnlyProvidedFields() {
    when(getSpeakerByIdUseCase.execute(any())).thenReturn(Optional.of(existing()));
    when(updateSpeakerUseCase.execute(any()))
        .thenReturn(UpdateSpeakerUseCase.Result.createSuccess(existing()));

    // Only set github; leave the others to keep their current values.
    String out = commands.speakerSetSocials(3L, null, null, "newgithub", null);

    assertThat(out).contains("Updated socials for speaker #3");
    org.mockito.Mockito.verify(updateSpeakerUseCase).execute(updateCaptor.capture());
    UpdateSpeakerUseCase.Input sent = updateCaptor.getValue();
    assertThat(sent.githubHandle()).isEqualTo("newgithub");
    assertThat(sent.linkedinUrl()).isEqualTo("https://linkedin/old");
    assertThat(sent.twitterHandle()).isEqualTo("oldtwitter");
    assertThat(sent.websiteUrl()).isEqualTo("https://old.example");
    assertThat(sent.name()).isEqualTo("Jane Dev");
  }

  @Test
  void setSocialsFailsWhenSpeakerMissing() {
    when(getSpeakerByIdUseCase.execute(any())).thenReturn(Optional.empty());

    String out = commands.speakerSetSocials(99L, "x", null, null, null);

    assertThat(out).startsWith("ERROR:").contains("not found");
  }

  @Test
  void speakerCreateReportsId() {
    SpeakerRecord created = existing();
    when(createSpeakerUseCase.execute(any()))
        .thenReturn(CreateSpeakerUseCase.Result.createSuccess(created));

    String out = commands.speakerCreate("Jane Dev", null, null, null, null, null);

    assertThat(out).contains("Created speaker #3").contains("Jane Dev");
  }
}
