package com.dominikdorn.javavienna.portal.usecase.admin.event.impl;

import java.time.Clock;
import java.time.OffsetDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.usecase.admin.event.SaveEventDraftUseCase;

@Service
@Transactional
public class SaveEventDraftUseCaseImpl implements SaveEventDraftUseCase {

  private final EventDraftPort eventDraftPort;
  private final Clock clock;

  public SaveEventDraftUseCaseImpl(EventDraftPort eventDraftPort, Clock clock) {
    this.eventDraftPort = eventDraftPort;
    this.clock = clock;
  }

  @Override
  public EventDraftRecord execute(EventDraftRecord eventDraft) {
    if (eventDraft == null) {
      throw new IllegalArgumentException("Event draft cannot be null");
    }

    // Update the timestamp
    EventDraftRecord eventToSave = eventDraft.withUpdatedAt(OffsetDateTime.now(clock));

    // Save and return the saved event
    return eventDraftPort.saveEventDraft(eventToSave);
  }
}
