package com.dominikdorn.javavienna.portal.adapter.in.shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.shell.core.autoconfigure.CommandRegistryAutoConfiguration;
import org.springframework.shell.core.command.CommandRegistry;

import com.dominikdorn.javavienna.portal.usecase.admin.event.GetEventDraftByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.image.LocalizeExternalImagesUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.CreateSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.DisplaySpeakerListAdminUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.UpdateSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.AddTalkResourceUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.AssignSpeakersToTalkUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.CreateTalkUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DisplayTalkListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.GetTalkByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.GetTalkSpeakerBiosUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.RemoveTalkResourceUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.SetTalkSpeakerBioUseCase;
import com.dominikdorn.javavienna.portal.usecase.event.GetAllEventsSortedUseCase;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetSpeakerByIdUseCase;

/**
 * Verifies the three shell command classes are discovered and registered by Spring Shell's
 * annotation scanning (so {@code @Component} + {@code @Command} is enough, no {@code @EnableCommand}
 * needed) and that the command names/options resolve. Uses mocked use cases so no database is
 * required.
 */
class ShellCommandRegistrationTest {

  @Test
  void dataCurationCommandsAreRegistered() {
    try (var ctx = new AnnotationConfigApplicationContext()) {
      ctx.registerBean(GetAllEventsSortedUseCase.class, () -> mock(GetAllEventsSortedUseCase.class));
      ctx.registerBean(GetEventDraftByIdUseCase.class, () -> mock(GetEventDraftByIdUseCase.class));
      ctx.registerBean(GetTalkByIdUseCase.class, () -> mock(GetTalkByIdUseCase.class));
      ctx.registerBean(
          DisplaySpeakerListAdminUseCase.class, () -> mock(DisplaySpeakerListAdminUseCase.class));
      ctx.registerBean(CreateSpeakerUseCase.class, () -> mock(CreateSpeakerUseCase.class));
      ctx.registerBean(UpdateSpeakerUseCase.class, () -> mock(UpdateSpeakerUseCase.class));
      ctx.registerBean(GetSpeakerByIdUseCase.class, () -> mock(GetSpeakerByIdUseCase.class));
      ctx.registerBean(DisplayTalkListUseCase.class, () -> mock(DisplayTalkListUseCase.class));
      ctx.registerBean(CreateTalkUseCase.class, () -> mock(CreateTalkUseCase.class));
      ctx.registerBean(
          AssignSpeakersToTalkUseCase.class, () -> mock(AssignSpeakersToTalkUseCase.class));
      ctx.registerBean(AddTalkResourceUseCase.class, () -> mock(AddTalkResourceUseCase.class));
      ctx.registerBean(RemoveTalkResourceUseCase.class, () -> mock(RemoveTalkResourceUseCase.class));
      ctx.registerBean(SetTalkSpeakerBioUseCase.class, () -> mock(SetTalkSpeakerBioUseCase.class));
      ctx.registerBean(GetTalkSpeakerBiosUseCase.class, () -> mock(GetTalkSpeakerBiosUseCase.class));
      ctx.registerBean(
          LocalizeExternalImagesUseCase.class, () -> mock(LocalizeExternalImagesUseCase.class));

      ctx.register(
          CommandRegistryAutoConfiguration.class,
          EventShellCommands.class,
          SpeakerShellCommands.class,
          TalkShellCommands.class,
          ImageShellCommands.class);
      ctx.refresh();

      CommandRegistry registry = ctx.getBean(CommandRegistry.class);

      assertThat(registry.getCommandByName("event-list")).isNotNull();
      assertThat(registry.getCommandByName("event-show")).isNotNull();
      assertThat(registry.getCommandByName("talk-create")).isNotNull();
      assertThat(registry.getCommandByName("talk-show")).isNotNull();
      assertThat(registry.getCommandByName("talk-add-resource")).isNotNull();
      assertThat(registry.getCommandByName("speaker-show")).isNotNull();
      assertThat(registry.getCommandByName("speaker-set-socials")).isNotNull();
      assertThat(registry.getCommandByName("talk-set-speaker-bio")).isNotNull();
      assertThat(registry.getCommandByName("talk-speaker-bios")).isNotNull();
      assertThat(registry.getCommandByName("localize-images")).isNotNull();
    }
  }
}
