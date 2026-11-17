package com.dominikdorn.javavienna.portal.adapter.in.shell;

import java.util.List;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.CommandGroup;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.CreateSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.DisplaySpeakerListAdminUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.UpdateSpeakerUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.dto.SpeakerListAdminViewData;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetSpeakerByIdUseCase;

/** Shell commands for creating speakers and filling in their social links during curation. */
@Component
@CommandGroup(name = "Data Curation")
public class SpeakerShellCommands {

  private final DisplaySpeakerListAdminUseCase displaySpeakerListAdminUseCase;
  private final CreateSpeakerUseCase createSpeakerUseCase;
  private final UpdateSpeakerUseCase updateSpeakerUseCase;
  private final GetSpeakerByIdUseCase getSpeakerByIdUseCase;

  public SpeakerShellCommands(
      DisplaySpeakerListAdminUseCase displaySpeakerListAdminUseCase,
      CreateSpeakerUseCase createSpeakerUseCase,
      UpdateSpeakerUseCase updateSpeakerUseCase,
      GetSpeakerByIdUseCase getSpeakerByIdUseCase) {
    this.displaySpeakerListAdminUseCase = displaySpeakerListAdminUseCase;
    this.createSpeakerUseCase = createSpeakerUseCase;
    this.updateSpeakerUseCase = updateSpeakerUseCase;
    this.getSpeakerByIdUseCase = getSpeakerByIdUseCase;
  }

  @Command(name = "speaker-list", description = "List speakers, optionally filtered by a search term")
  public String speakerList(
      @Option(longName = "search", description = "Filter by name/bio") String search) {
    DisplaySpeakerListAdminUseCase.Input input =
        (search == null || search.isBlank())
            ? DisplaySpeakerListAdminUseCase.Input.all()
            : DisplaySpeakerListAdminUseCase.Input.withSearch(search.trim());
    return formatSpeakers(displaySpeakerListAdminUseCase.execute(input));
  }

  @Command(name = "speaker-show", description = "Show one speaker with bio and social links")
  public String speakerShow(@Option(longName = "id", required = true) Long id) {
    return getSpeakerByIdUseCase
        .execute(new GetSpeakerByIdUseCase.Input(id))
        .map(SpeakerShellCommands::formatSpeaker)
        .orElse("ERROR: Speaker not found with ID: " + id);
  }

  static String formatSpeaker(SpeakerRecord s) {
    return "Speaker #" + s.id() + "  " + s.name() + (s.active() ? "" : "  [inactive]") + "\n"
        + "linkedin: " + nvl(s.linkedinUrl()) + "\n"
        + "twitter:  " + nvl(s.twitterHandle()) + "\n"
        + "github:   " + nvl(s.githubHandle()) + "\n"
        + "website:  " + nvl(s.websiteUrl()) + "\n"
        + "--- bio ---\n"
        + (s.bio() != null ? s.bio() : "(none)");
  }

  private static String nvl(String v) {
    return (v == null || v.isBlank()) ? "-" : v;
  }

  @Command(
      name = "speaker-rename",
      description = "Rename a speaker (fixes placeholder/incomplete names; keeps all other fields)")
  public String speakerRename(
      @Option(longName = "id", required = true) Long id,
      @Option(longName = "name", required = true) String name) {
    var existing = getSpeakerByIdUseCase.execute(new GetSpeakerByIdUseCase.Input(id));
    if (existing.isEmpty()) {
      return "ERROR: Speaker not found with ID: " + id;
    }
    SpeakerRecord s = existing.get();
    String newName = ShellValues.resolve(name).trim();
    var result =
        updateSpeakerUseCase.execute(
            new UpdateSpeakerUseCase.Input(
                s.id(),
                newName,
                s.bio(),
                s.profilePicUrl(),
                s.profileImageUuid(),
                s.linkedinUrl(),
                s.twitterHandle(),
                s.githubHandle(),
                s.websiteUrl(),
                s.active()));
    return result.success()
        ? "Renamed speaker #" + id + " to '" + newName + "'"
        : "ERROR: " + result.errorMessage();
  }

  @Command(name = "speaker-create", description = "Create a new speaker")
  public String speakerCreate(
      @Option(longName = "name", required = true) String name,
      @Option(longName = "bio") String bio,
      @Option(longName = "linkedin") String linkedinUrl,
      @Option(longName = "twitter") String twitterHandle,
      @Option(longName = "github") String githubHandle,
      @Option(longName = "website") String websiteUrl) {
    var result =
        createSpeakerUseCase.execute(
            new CreateSpeakerUseCase.Input(
                name,
                ShellValues.resolve(bio),
                null,
                null,
                linkedinUrl,
                twitterHandle,
                githubHandle,
                websiteUrl,
                true));
    return result.success()
        ? "Created speaker #" + result.speaker().id() + " (" + result.speaker().name() + ")"
        : "ERROR: " + result.errorMessage();
  }

  @Command(
      name = "speaker-set-socials",
      description = "Set social links on an existing speaker (omitted options keep the current value)")
  public String speakerSetSocials(
      @Option(longName = "id", required = true) Long id,
      @Option(longName = "linkedin") String linkedinUrl,
      @Option(longName = "twitter") String twitterHandle,
      @Option(longName = "github") String githubHandle,
      @Option(longName = "website") String websiteUrl) {
    var existing = getSpeakerByIdUseCase.execute(new GetSpeakerByIdUseCase.Input(id));
    if (existing.isEmpty()) {
      return "ERROR: Speaker not found with ID: " + id;
    }
    SpeakerRecord s = existing.get();
    var result =
        updateSpeakerUseCase.execute(
            new UpdateSpeakerUseCase.Input(
                s.id(),
                s.name(),
                s.bio(),
                s.profilePicUrl(),
                s.profileImageUuid(),
                linkedinUrl != null ? linkedinUrl : s.linkedinUrl(),
                twitterHandle != null ? twitterHandle : s.twitterHandle(),
                githubHandle != null ? githubHandle : s.githubHandle(),
                websiteUrl != null ? websiteUrl : s.websiteUrl(),
                s.active()));
    return result.success()
        ? "Updated socials for speaker #" + id
        : "ERROR: " + result.errorMessage();
  }

  static String formatSpeakers(SpeakerListAdminViewData data) {
    List<SpeakerListAdminViewData.SpeakerAdminItem> speakers = data.speakers();
    if (speakers == null || speakers.isEmpty()) {
      return "No speakers found.";
    }
    StringBuilder sb = new StringBuilder();
    sb.append(String.format("%-6s  %-30s  %s%n", "ID", "NAME", "SOCIALS"));
    for (var s : speakers) {
      sb.append(String.format("%-6s  %-30s  %s%n", s.id(), s.name(), s.hasSocialLinks() ? "yes" : "-"));
    }
    sb.append(speakers.size()).append(" speaker(s).");
    return sb.toString();
  }
}
