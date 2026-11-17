package com.dominikdorn.javavienna.portal.usecase.event.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.usecase.event.GetAllEventsSortedUseCase;

@Service
@Transactional(readOnly = true)
public class GetAllEventsSortedUseCaseImpl implements GetAllEventsSortedUseCase {

  private final EventDraftPort eventDraftPort;

  public GetAllEventsSortedUseCaseImpl(EventDraftPort eventDraftPort) {
    this.eventDraftPort = eventDraftPort;
  }

  @Override
  public List<EventDraftRecord> execute(Void input) {
    // Get all events - wrap in ArrayList to ensure mutability
    List<EventDraftRecord> events = new ArrayList<>(eventDraftPort.getAllEventDrafts());

    // Sort by date (newest first)
    events.sort(
        (a, b) -> {
          if (a.startDateTime() == null && b.startDateTime() == null) {
            return 0;
          }
          if (a.startDateTime() == null) {
            return 1;
          }
          if (b.startDateTime() == null) {
            return -1;
          }
          return b.startDateTime().compareTo(a.startDateTime());
        });

    return events;
  }
}
