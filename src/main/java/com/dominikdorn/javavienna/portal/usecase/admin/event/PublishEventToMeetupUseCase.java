package com.dominikdorn.javavienna.portal.usecase.admin.event;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for publishing an event to Meetup.
 * Takes an event ID and publishes it to the Meetup platform.
 */
public interface PublishEventToMeetupUseCase extends UseCase<Long, PublishEventToMeetupUseCase.Result> {
    
    record Result(
        boolean success,
        String meetupEventId,
        String meetupEventUrl,
        String errorMessage
    ) {
        public static Result success(String meetupEventId, String meetupEventUrl) {
            return new Result(true, meetupEventId, meetupEventUrl, null);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, null, null, errorMessage);
        }
    }
}