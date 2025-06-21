package com.dominikdorn.javavienna.portal.usecase.admin.event;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for duplicating an event along with its talks.
 * Returns the ID of the newly created event.
 */
public interface DuplicateEventUseCase extends UseCase<Long, DuplicateEventUseCase.Result> {
    
    record Result(
        Long newEventId,
        String newEventTitle,
        boolean success,
        String errorMessage
    ) {
        public static Result success(Long newEventId, String newEventTitle) {
            return new Result(newEventId, newEventTitle, true, null);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(null, null, false, errorMessage);
        }
    }
}