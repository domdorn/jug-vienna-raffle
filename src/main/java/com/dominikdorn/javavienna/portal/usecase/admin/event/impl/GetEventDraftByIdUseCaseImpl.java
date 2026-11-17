package com.dominikdorn.javavienna.portal.usecase.admin.event.impl;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.usecase.admin.event.GetEventDraftByIdUseCase;

@Service
@Transactional(readOnly = true)
public class GetEventDraftByIdUseCaseImpl implements GetEventDraftByIdUseCase {

  private final EventDraftPort eventDraftPort;

  public GetEventDraftByIdUseCaseImpl(EventDraftPort eventDraftPort) {
    this.eventDraftPort = eventDraftPort;
  }

  @Override
  public Optional<EventDraftRecord> execute(Long eventId) {
    if (eventId == null) {
      return Optional.empty();
    }
    return eventDraftPort.findById(eventId);
  }
}
