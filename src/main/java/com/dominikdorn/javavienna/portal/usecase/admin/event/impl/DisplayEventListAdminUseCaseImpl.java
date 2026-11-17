package com.dominikdorn.javavienna.portal.usecase.admin.event.impl;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.port.out.TalkPort;
import com.dominikdorn.javavienna.portal.usecase.admin.event.DisplayEventListAdminUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.event.dto.EventListAdminViewData;
import com.dominikdorn.javavienna.portal.usecase.admin.event.dto.EventListAdminViewData.EventAdminItem;

@Service
@Transactional(readOnly = true)
public class DisplayEventListAdminUseCaseImpl implements DisplayEventListAdminUseCase {

  private final EventDraftPort eventDraftPort;
  private final TalkPort talkPort;

  public DisplayEventListAdminUseCaseImpl(EventDraftPort eventDraftPort, TalkPort talkPort) {
    this.eventDraftPort = eventDraftPort;
    this.talkPort = talkPort;
  }

  @Override
  public EventListAdminViewData execute(Input input) {
    // Get all events
    List<EventDraftRecord> events = eventDraftPort.getAllEventDrafts();

    // Apply status filter if provided
    if (input.statusFilter() != null && !input.statusFilter().isBlank()) {
      try {
        EventDraftRecord.EventDraftStatus status =
            EventDraftRecord.EventDraftStatus.valueOf(input.statusFilter());
        events = eventDraftPort.getEventDraftsByStatus(status);
      } catch (IllegalArgumentException e) {
        // Invalid status, keep all events
      }
    }

    // Apply search filter if provided
    if (input.searchTerm() != null && !input.searchTerm().isBlank()) {
      String searchLower = input.searchTerm().toLowerCase();
      events =
          events.stream()
              .filter(
                  event ->
                      event.title().toLowerCase().contains(searchLower)
                          || (event.description() != null
                              && event.description().toLowerCase().contains(searchLower)))
              .toList();
    }

    // Sort by date (newest first)
    events = new ArrayList<>(events);
    events.sort(
        (a, b) -> {
          if (a.startDateTime() == null && b.startDateTime() == null) {
            return b.id().compareTo(a.id()); // Fall back to ID
          }
          if (a.startDateTime() == null) return 1;
          if (b.startDateTime() == null) return -1;
          return b.startDateTime().compareTo(a.startDateTime());
        });

    // Fetch talks for all events
    Map<Long, List<TalkRecord>> talksByEventId = new HashMap<>();
    for (EventDraftRecord event : events) {
      if (event.id() != null) {
        talksByEventId.put(event.id(), talkPort.findByEventId(event.id()));
      }
    }

    // Transform to view data
    List<EventAdminItem> eventItems =
        events.stream()
            .map(
                event -> {
                  List<TalkRecord> talks = talksByEventId.getOrDefault(event.id(), List.of());

                  // Convert to Vienna time if available
                  ZonedDateTime viennaStartTime = null;
                  if (event.startDateTime() != null) {
                    viennaStartTime =
                        event.startDateTime().atZoneSameInstant(ZoneId.of("Europe/Vienna"));
                  }

                  // Determine display status
                  String displayStatus = getDisplayStatus(event.status());

                  // Determine permissions based on status
                  boolean canEdit = true; // All events can be edited
                  boolean canDuplicate = true; // All events can be duplicated
                  boolean canPublishToMeetup =
                      event.status() == EventDraftRecord.EventDraftStatus.READY_TO_PUBLISH;
                  boolean canSyncWithMeetup =
                      event.status() == EventDraftRecord.EventDraftStatus.PUBLISHED
                          && event.meetupEventId() != null
                          && !event.meetupEventId().isBlank();
                  boolean hasFailedStatus =
                      event.status() == EventDraftRecord.EventDraftStatus.PUBLISH_FAILED;

                  // Convert meetupEventId from String to Long if needed
                  Long meetupEventIdLong = null;
                  if (event.meetupEventId() != null && !event.meetupEventId().isBlank()) {
                    try {
                      meetupEventIdLong = Long.parseLong(event.meetupEventId());
                    } catch (NumberFormatException e) {
                      // Keep as null if not a valid long
                    }
                  }

                  return new EventAdminItem(
                      event.id(),
                      event.title(),
                      event.description(),
                      event.startDateTime(),
                      viennaStartTime,
                      event.status().name(),
                      displayStatus,
                      meetupEventIdLong,
                      event.meetupEventUrl(),
                      event.prizesEnabled(),
                      talks.size(),
                      0, // participant count - not implemented yet
                      canEdit,
                      canDuplicate,
                      canPublishToMeetup,
                      canSyncWithMeetup,
                      hasFailedStatus);
                })
            .toList();

    return new EventListAdminViewData(eventItems, eventItems.size());
  }

  private String getDisplayStatus(EventDraftRecord.EventDraftStatus status) {
    return switch (status) {
      case DRAFT -> "Draft";
      case READY_TO_PUBLISH -> "Ready to Publish";
      case PUBLISHED -> "Published";
      case PUBLISH_FAILED -> "Failed to Publish";
    };
  }
}
