package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

import java.util.List;

/**
 * Use case for assigning speakers to a talk.
 */
public interface AssignSpeakersToTalkUseCase extends UseCase<AssignSpeakersToTalkUseCase.Input, AssignSpeakersToTalkUseCase.Result> {
    
    record Input(
        Long talkId,
        List<Long> speakerIds
    ) {}
    
    record Result(
        boolean success,
        int speakersAssigned,
        String errorMessage
    ) {
        public static Result createSuccess(int speakersAssigned) {
            return new Result(true, speakersAssigned, null);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, 0, errorMessage);
        }
    }
}