package com.dominikdorn.javavienna.portal.adapter.in.shell;

import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.CommandGroup;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.usecase.admin.event.GetEventDraftByIdUseCase;
import com.dominikdorn.javavienna.portal.usecase.event.GetAllEventsSortedUseCase;

/** Shell commands for inspecting events while curating talk data. */
@Component
@CommandGroup(name = "Data Curation")
public class EventShellCommands {

  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

  private final GetAllEventsSortedUseCase getAllEventsSortedUseCase;
  private final GetEventDraftByIdUseCase getEventDraftByIdUseCase;

  public EventShellCommands(
      GetAllEventsSortedUseCase getAllEventsSortedUseCase,
      GetEventDraftByIdUseCase getEventDraftByIdUseCase) {
    this.getAllEventsSortedUseCase = getAllEventsSortedUseCase;
    this.getEventDraftByIdUseCase = getEventDraftByIdUseCase;
  }

  @Command(name = "event-list", description = "List all events (id, date, title) sorted by date")
  public String eventList() {
    List<EventDraftRecord> events = getAllEventsSortedUseCase.execute(null);
    return formatEvents(events);
  }

  @Command(name = "event-show", description = "Show an event's metadata and full description (prose)")
  public String eventShow(@Option(longName = "event", required = true) Long eventId) {
    return getEventDraftByIdUseCase
        .execute(eventId)
        .map(EventShellCommands::formatEvent)
        .orElse("ERROR: Event not found with ID: " + eventId);
  }

  static String formatEvent(EventDraftRecord e) {
    String date = e.startDateTime() != null ? DATE.format(e.startDateTime()) : "-";
    return "Event #" + e.id() + "  [" + date + "]  " + e.status() + "\n"
        + "Title: " + e.title() + "\n"
        + "--- description ---\n"
        + (e.description() != null ? e.description() : "(none)");
  }

  static String formatEvents(List<EventDraftRecord> events) {
    if (events == null || events.isEmpty()) {
      return "No events found.";
    }
    StringBuilder sb = new StringBuilder();
    sb.append(String.format("%-6s  %-10s  %s%n", "ID", "DATE", "TITLE"));
    for (EventDraftRecord e : events) {
      String date = e.startDateTime() != null ? DATE.format(e.startDateTime()) : "-";
      sb.append(String.format("%-6s  %-10s  %s%n", e.id(), date, e.title()));
    }
    sb.append(events.size()).append(" event(s).");
    return sb.toString();
  }
}
