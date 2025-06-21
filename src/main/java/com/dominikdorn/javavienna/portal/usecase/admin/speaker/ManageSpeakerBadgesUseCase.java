package com.dominikdorn.javavienna.portal.usecase.admin.speaker;

import com.dominikdorn.javavienna.portal.usecase.UseCase;

import java.util.List;

/**
 * Use case for managing badges assigned to a speaker.
 */
public interface ManageSpeakerBadgesUseCase extends UseCase<ManageSpeakerBadgesUseCase.Input, ManageSpeakerBadgesUseCase.Result> {
    
    record Input(
        Long speakerId,
        List<Long> badgeIds
    ) {}
    
    record Result(
        boolean success,
        int badgesAssigned,
        String errorMessage
    ) {
        public static Result createSuccess(int badgesAssigned) {
            return new Result(true, badgesAssigned, null);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, 0, errorMessage);
        }
    }
}