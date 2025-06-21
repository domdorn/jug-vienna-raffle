package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;

import java.util.List;

/**
 * Use case for updating an existing talk.
 */
public interface UpdateTalkUseCase extends UseCase<UpdateTalkUseCase.Input, UpdateTalkUseCase.Result> {
    
    record Input(
        Long id,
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