package com.dominikdorn.javavienna.portal.usecase.meetup.impl;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetExternalEventWithRSVPsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetExternalEventWithRSVPsUseCaseImpl implements GetExternalEventWithRSVPsUseCase {
    
    private final MeetupClientPort meetupClientPort;
    
    @Override
    public Optional<EventRecord> execute(String meetupId) {
        return meetupClientPort.getEventWithRSVPs(meetupId)
                .map(eventWithRSVPs -> {
                    // Convert EventRecordWithRSVPs to EventRecord
                    // The MeetupAPIServiceImpl was doing this conversion, now we do it here
                    return new EventRecord(
                            null, // No ID since this is from external API
                            eventWithRSVPs.meetupId(),
                            eventWithRSVPs.title(),
                            eventWithRSVPs.description(),
                            eventWithRSVPs.eventDate(),
                            null, // No venue info
                            null  // No URL in this API response
                    );
                });
    }
}