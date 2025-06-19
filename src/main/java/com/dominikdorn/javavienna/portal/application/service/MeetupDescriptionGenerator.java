package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.port.in.DescriptionGeneratorService;
import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.domain.service.EventDescriptionGenerator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Application service that delegates event description generation to the domain service.
 * This service acts as an adapter between the port interface and the domain service.
 */
@Service
public class MeetupDescriptionGenerator implements DescriptionGeneratorService {

    private final EventDescriptionGenerator domainService = new EventDescriptionGenerator();
    
    @Override
    public String generateDescription(EventDraftRecord event, List<TalkRecord> talks, Map<Long, SpeakerRecord> speakers) {
        // Delegate to domain service for business logic
        return domainService.generateDescription(event, talks, speakers);
    }
}