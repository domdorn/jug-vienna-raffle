package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.port.in.EventDraftApplicationService;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventDraftApplicationServiceImpl implements EventDraftApplicationService {

    private final EventDraftPort eventDraftPort;

    @Override
    @Transactional(readOnly = true)
    public Optional<EventDraftRecord> getEventDraftById(Long id) {
        log.debug("Getting event draft by id: {}", id);
        return eventDraftPort.getEventDraftById(id);
    }

    @Override
    @Transactional
    public EventDraftRecord saveEventDraft(EventDraftRecord eventDraft) {
        log.debug("Saving event draft: {}", eventDraft.title());
        return eventDraftPort.saveEventDraft(eventDraft);
    }

}