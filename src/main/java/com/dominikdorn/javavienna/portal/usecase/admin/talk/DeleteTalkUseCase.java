package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

/**
 * Use case for deleting a talk from an event.
 */
public interface DeleteTalkUseCase extends UseCase<Long, DeleteTalkUseCase.Result> {
    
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