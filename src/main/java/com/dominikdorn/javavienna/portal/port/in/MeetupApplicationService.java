package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.common.exception.MeetupApiException;

/**
 * Application service for Meetup integration operations
 */
public interface MeetupApplicationService {
    
    /**
     * Publish an event to Meetup
     */
    void publishToMeetup(Long eventId) throws MeetupApiException;
    
    /**
     * Sync an event with Meetup
     */
    void syncWithMeetup(Long eventId) throws MeetupApiException;
}
