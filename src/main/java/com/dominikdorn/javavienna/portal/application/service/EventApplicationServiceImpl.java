package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.port.in.EventApplicationService;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventApplicationServiceImpl implements EventApplicationService {

    private final EventDraftPort eventDraftPort;

    @Override
    @Transactional(readOnly = true)
    public List<EventDraftRecord> getAllEventsSortedByDate() {
        log.debug("Getting all events sorted by date");
        // Get all events from the database
        List<EventDraftRecord> allEvents = eventDraftPort.getAllEventDrafts();

        // Filter and sort
        return allEvents.stream()
            .filter(event -> event.startDateTime() != null)
            .sorted((a, b) -> b.startDateTime().compareTo(a.startDateTime())) // Newest first
            .collect(Collectors.toList());
    }

}