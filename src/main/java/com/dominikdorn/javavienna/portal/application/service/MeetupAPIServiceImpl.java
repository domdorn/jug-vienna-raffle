package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.in.MeetupAPIService;
import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of the MeetupService that communicates with the external Meetup API
 * while adhering to hexagonal architecture principles
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MeetupAPIServiceImpl implements MeetupAPIService {

    private final MeetupClientPort meetupClientPort;

    @Override
    public List<EventRecord> getExternalEvents() {
        return meetupClientPort.getEvents();
    }

    @Override
    public Optional<EventRecord> getExternalEvent(String meetupId) {
        return meetupClientPort.getEvent(meetupId);
    }

    @Override
    public Optional<EventRecord> getExternalEventWithRSVPs(String meetupId) {
        return meetupClientPort.getEventWithRSVPs(meetupId)
                .map(eventWithRSVPs -> {
                    // Convert to EventRecord with additional participants info
                    EventRecord baseEvent = new EventRecord(
                            null, // No ID since this is from external API
                            eventWithRSVPs.meetupId(),
                            eventWithRSVPs.title(),
                            eventWithRSVPs.description(),
                            eventWithRSVPs.eventDate(),
                            null, // No venue info
                            null  // No URL in this API response
                    );

                    // Here you could add participant info if needed
                    return baseEvent;
                });
    }
    
    @Override
    public String getCurrentUser() {
        return meetupClientPort.getCurrentUser();
    }
    
    @Override
    public String getCurrentUserInGroup() {
        return meetupClientPort.getCurrentUserInGroup();
    }
    
    @Override
    public String getCurrentUserGroups() {
        return meetupClientPort.getCurrentUserGroups();
    }
    
    @Override
    public String executeLegacyQuery(String query) {
        return meetupClientPort.executeLegacyQuery(query);
    }
    
    @Override
    public String executeNewQuery(String query) {
        return meetupClientPort.executeNewQuery(query);
    }
}