package com.dominikdorn.javavienna.portal.usecase.admin.speaker;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for deleting/deactivating a speaker.
 * Note: We typically deactivate speakers rather than deleting them to preserve data integrity.
 */
public interface DeleteSpeakerUseCase extends UseCase<Long, DeleteSpeakerUseCase.Result> {
    
    record Result(
        boolean success,
        String errorMessage
    ) {
        public static Result createSuccess() {
            return new Result(true, null);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, errorMessage);
        }
    }
}