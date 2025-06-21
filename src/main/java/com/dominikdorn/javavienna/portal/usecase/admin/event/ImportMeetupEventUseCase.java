package com.dominikdorn.javavienna.portal.usecase.admin.event;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for importing an event from Meetup.
 * Fetches event data from Meetup and creates a local event draft.
 */
public interface ImportMeetupEventUseCase extends UseCase<String, ImportMeetupEventUseCase.Result> {
    
    record Result(
        boolean success,
        Long eventId,
        String eventTitle,
        String errorMessage
    ) {
        public static Result success(Long eventId, String eventTitle) {
            return new Result(true, eventId, eventTitle, null);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, null, null, errorMessage);
        }
    }
}