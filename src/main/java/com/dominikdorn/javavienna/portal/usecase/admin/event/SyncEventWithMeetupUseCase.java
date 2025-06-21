package com.dominikdorn.javavienna.portal.usecase.admin.event;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

import java.time.OffsetDateTime;

/**
 * Use case for synchronizing an event with Meetup.
 * Updates an already published event on the Meetup platform.
 */
public interface SyncEventWithMeetupUseCase extends UseCase<Long, SyncEventWithMeetupUseCase.Result> {
    
    record Result(
        boolean success,
        OffsetDateTime lastSyncedAt,
        String errorMessage
    ) {
        public static Result success(OffsetDateTime lastSyncedAt) {
            return new Result(true, lastSyncedAt, null);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
}