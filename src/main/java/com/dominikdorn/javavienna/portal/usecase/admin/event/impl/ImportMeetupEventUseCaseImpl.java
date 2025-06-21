package com.dominikdorn.javavienna.portal.usecase.admin.event.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.admin.event.ImportMeetupEventUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ImportMeetupEventUseCaseImpl implements ImportMeetupEventUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(ImportMeetupEventUseCaseImpl.class);
    
    private final MeetupPort meetupPort;
    
    @Override
    public Result execute(String meetupEventId) {
        if (meetupEventId == null || meetupEventId.trim().isEmpty()) {
            return Result.failure("Meetup event ID is required");
        }
        
        try {
            // Import the event from Meetup
            EventRecord importedEvent = meetupPort.importEvent(meetupEventId);
            
            logger.info("Successfully imported Meetup event {} with local ID {}", 
                       meetupEventId, importedEvent.id());
            
            return Result.success(importedEvent.id(), importedEvent.title());
            
        } catch (Exception e) {
            logger.error("Failed to import Meetup event {}", meetupEventId, e);
            return Result.failure("Failed to import event: " + e.getMessage());
        }
    }
}