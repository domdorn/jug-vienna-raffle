package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;

import java.util.List;

/**
 * Use case for creating a new talk for an event.
 */
public interface CreateTalkUseCase extends UseCase<CreateTalkUseCase.Input, CreateTalkUseCase.Result> {
    
    record Input(
        Long eventId,
        String title,
        String description,
        List<Long> speakerIds
    ) {}
    
    record Result(
        boolean success,
        TalkRecord talk,
        String errorMessage
    ) {
        public static Result createSuccess(TalkRecord talk) {
            return new Result(true, talk, null);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, null, errorMessage);
        }
    }
}