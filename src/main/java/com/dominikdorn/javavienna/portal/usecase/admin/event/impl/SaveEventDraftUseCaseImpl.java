package com.dominikdorn.javavienna.portal.usecase.admin.event.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.port.out.EventDraftPort;
import com.dominikdorn.javavienna.portal.usecase.admin.event.SaveEventDraftUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class SaveEventDraftUseCaseImpl implements SaveEventDraftUseCase {
    
    private final EventDraftPort eventDraftPort;
    
    @Override
    public EventDraftRecord execute(EventDraftRecord eventDraft) {
        if (eventDraft == null) {
            throw new IllegalArgumentException("Event draft cannot be null");
        }
        
        // Update the timestamp
        EventDraftRecord eventToSave = eventDraft.withUpdatedAt(OffsetDateTime.now());
        
        // Save and return the saved event
        return eventDraftPort.saveEventDraft(eventToSave);
    }
}