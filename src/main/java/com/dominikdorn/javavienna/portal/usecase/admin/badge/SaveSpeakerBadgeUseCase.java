package com.dominikdorn.javavienna.portal.usecase.admin.badge;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;

public interface SaveSpeakerBadgeUseCase {
    
    Result execute(Input input);
    
    record Input(
        SpeakerBadgeRecord badge
    ) {}
    
    record Result(
        boolean success,
        String errorMessage,
        SpeakerBadgeRecord savedBadge
    ) {
        public static Result createSuccess(SpeakerBadgeRecord savedBadge) {
            return new Result(true, null, savedBadge);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, errorMessage, null);
        }
    }
}