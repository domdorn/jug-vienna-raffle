package com.dominikdorn.javavienna.portal.adapter.in.shell;

import java.util.ArrayList;
import java.util.List;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.CommandGroup;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkResourceRecord;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.AddTalkResourceUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.AssignSpeakersToTalkUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.CreateTalkUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.DisplayTalkListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.GetTalkByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.GetTalkSpeakerBiosUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.RemoveTalkResourceUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.SetTalkSpeakerBioUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.dto.TalkListAdminViewData;

/** Shell commands for splitting event prose into talks and attaching resources. */
@Component
@CommandGroup(name = "Data Curation")
public class TalkShellCommands {

  private final DisplayTalkListUseCase displayTalkListUseCase;
  private final GetTalkByIdUseCase getTalkByIdUseCase;
  private final CreateTalkUseCase createTalkUseCase;
  private final AssignSpeakersToTalkUseCase assignSpeakersToTalkUseCase;
  private final AddTalkResourceUseCase addTalkResourceUseCase;
  private final RemoveTalkResourceUseCase removeTalkResourceUseCase;
  private final SetTalkSpeakerBioUseCase setTalkSpeakerBioUseCase;
  private final GetTalkSpeakerBiosUseCase getTalkSpeakerBiosUseCase;

  public TalkShellCommands(
      DisplayTalkListUseCase displayTalkListUseCase,
      GetTalkByIdUseCase getTalkByIdUseCase,
      CreateTalkUseCase createTalkUseCase,
      AssignSpeakersToTalkUseCase assignSpeakersToTalkUseCase,
      AddTalkResourceUseCase addTalkResourceUseCase,
      RemoveTalkResourceUseCase removeTalkResourceUseCase,
      SetTalkSpeakerBioUseCase setTalkSpeakerBioUseCase,
      GetTalkSpeakerBiosUseCase getTalkSpeakerBiosUseCase) {
    this.displayTalkListUseCase = displayTalkListUseCase;
    this.getTalkByIdUseCase = getTalkByIdUseCase;
    this.createTalkUseCase = createTalkUseCase;
    this.assignSpeakersToTalkUseCase = assignSpeakersToTalkUseCase;
    this.addTalkResourceUseCase = addTalkResourceUseCase;
    this.removeTalkResourceUseCase = removeTalkResourceUseCase;
    this.setTalkSpeakerBioUseCase = setTalkSpeakerBioUseCase;
    this.getTalkSpeakerBiosUseCase = getTalkSpeakerBiosUseCase;
  }

  @Command(name = "talk-list", description = "List the talks of an event (id, order, title, speakers)")
  public String talkList(@Option(longName = "event", required = true) Long eventId) {
    return formatTalks(displayTalkListUseCase.execute(new DisplayTalkListUseCase.Input(eventId)));
  }

  @Command(name = "talk-show", description = "Show one talk with its description, speaker ids and resources")
  public String talkShow(@Option(longName = "talk", required = true) Long talkId) {
    return getTalkByIdUseCase
        .execute(talkId)
        .map(TalkShellCommands::formatTalk)
        .orElse("ERROR: Talk not found with ID: " + talkId);
  }

  static String formatTalk(TalkRecord t) {
    StringBuilder sb = new StringBuilder();
    sb.append("Talk #").append(t.id()).append("  (order ").append(t.orderIndex()).append(")\n");
    sb.append("Title: ").append(t.title()).append('\n');
    sb.append("Speaker ids: ").append(t.speakerIds()).append('\n');
    sb.append("--- description ---\n").append(t.description() != null ? t.description() : "(none)");
    sb.append("\n--- resources ---\n");
    if (t.resources() == null || t.resources().isEmpty()) {
      sb.append("(none)");
    } else {
      sb.append(String.format("%-6s  %-7s  %-40s  %s%n", "ID", "TYPE", "URL", "TITLE"));
      for (TalkResourceRecord r : t.resources()) {
        sb.append(
            String.format(
                "%-6s  %-7s  %-40s  %s%n",
                r.id(), r.resourceType(), r.url(), r.title() != null ? r.title() : ""));
      }
    }
    return sb.toString();
  }

  @Command(name = "talk-create", description = "Create a talk under an event")
  public String talkCreate(
      @Option(longName = "event", required = true) Long eventId,
      @Option(longName = "title", required = true) String title,
      @Option(longName = "description") String description) {
    var result =
        createTalkUseCase.execute(
            new CreateTalkUseCase.Input(
                eventId, ShellValues.resolve(title), ShellValues.resolve(description), List.of()));
    return result.success()
        ? "Created talk #" + result.talk().id() + " (" + result.talk().title() + ")"
        : "ERROR: " + result.errorMessage();
  }

  @Command(name = "talk-assign-speakers", description = "Assign speakers to a talk (comma-separated ids)")
  public String talkAssignSpeakers(
      @Option(longName = "talk", required = true) Long talkId,
      @Option(longName = "speakers", required = true) String speakerIds) {
    List<Long> ids = parseIds(speakerIds);
    if (ids.isEmpty()) {
      return "ERROR: No valid speaker ids given";
    }
    var result =
        assignSpeakersToTalkUseCase.execute(
            new AssignSpeakersToTalkUseCase.Input(talkId, ids));
    return result.success()
        ? "Assigned " + result.speakersAssigned() + " speaker(s) to talk #" + talkId
        : "ERROR: " + result.errorMessage();
  }

  @Command(name = "talk-add-resource", description = "Add a SLIDES/CODE/VIDEO resource to a talk")
  public String talkAddResource(
      @Option(longName = "talk", required = true) Long talkId,
      @Option(longName = "type", required = true) TalkResourceRecord.ResourceType type,
      @Option(longName = "url", required = true) String url,
      @Option(longName = "title") String title) {
    var result =
        addTalkResourceUseCase.execute(
            new AddTalkResourceUseCase.Input(talkId, type, url, title));
    return result.success()
        ? "Added " + result.resource().resourceType() + " resource #" + result.resource().id()
            + " to talk #" + talkId
        : "ERROR: " + result.errorMessage();
  }

  @Command(name = "talk-remove-resource", description = "Remove a talk resource by its id")
  public String talkRemoveResource(
      @Option(longName = "resource", required = true) Long resourceId) {
    var result = removeTalkResourceUseCase.execute(new RemoveTalkResourceUseCase.Input(resourceId));
    return result.success() ? "Removed resource #" + resourceId : "ERROR: " + result.errorMessage();
  }

  @Command(
      name = "talk-set-speaker-bio",
      description =
          "Set a speaker's per-talk bio (omit --bio to clear it and fall back to the default bio)")
  public String talkSetSpeakerBio(
      @Option(longName = "talk", required = true) Long talkId,
      @Option(longName = "speaker", required = true) Long speakerId,
      @Option(longName = "bio") String bio) {
    var result =
        setTalkSpeakerBioUseCase.execute(
            new SetTalkSpeakerBioUseCase.Input(talkId, speakerId, ShellValues.resolve(bio)));
    if (!result.success()) {
      return "ERROR: " + result.errorMessage();
    }
    return result.cleared()
        ? "Cleared per-talk bio for speaker #" + speakerId + " on talk #" + talkId
            + " (now uses default bio)"
        : "Set per-talk bio for speaker #" + speakerId + " on talk #" + talkId;
  }

  @Command(
      name = "talk-speaker-bios",
      description = "Show each speaker's effective bio for a talk (per-talk override or default)")
  public String talkSpeakerBios(@Option(longName = "talk", required = true) Long talkId) {
    List<GetTalkSpeakerBiosUseCase.SpeakerBio> bios = getTalkSpeakerBiosUseCase.execute(talkId);
    if (bios.isEmpty()) {
      return "No speakers for talk #" + talkId + ".";
    }
    StringBuilder sb = new StringBuilder();
    for (var b : bios) {
      sb.append("Speaker #").append(b.speakerId()).append("  ").append(b.speakerName());
      sb.append(b.overridden() ? "  [per-talk bio]" : "  [default bio]").append('\n');
      sb.append(b.effectiveBio() != null ? b.effectiveBio() : "(no bio)").append("\n\n");
    }
    return sb.toString().stripTrailing();
  }

  static List<Long> parseIds(String csv) {
    List<Long> ids = new ArrayList<>();
    if (csv == null) {
      return ids;
    }
    for (String part : csv.split(",")) {
      String trimmed = part.trim();
      if (!trimmed.isEmpty()) {
        ids.add(Long.parseLong(trimmed));
      }
    }
    return ids;
  }

  static String formatTalks(TalkListAdminViewData data) {
    List<TalkListAdminViewData.TalkAdminItem> talks = data.talks();
    if (talks == null || talks.isEmpty()) {
      return "No talks for event '" + data.eventTitle() + "' (#" + data.eventId() + ").";
    }
    StringBuilder sb = new StringBuilder();
    sb.append("Talks for '").append(data.eventTitle()).append("' (#").append(data.eventId()).append("):\n");
    sb.append(String.format("%-6s  %-5s  %-40s  %s%n", "ID", "ORDER", "TITLE", "SPEAKERS"));
    for (var t : talks) {
      sb.append(
          String.format(
              "%-6s  %-5s  %-40s  %s%n", t.id(), t.orderPosition(), t.title(), t.getSpeakerNames()));
    }
    sb.append(talks.size()).append(" talk(s).");
    return sb.toString();
  }
}
