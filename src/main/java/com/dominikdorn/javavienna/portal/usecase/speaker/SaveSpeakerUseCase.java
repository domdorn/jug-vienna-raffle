package com.dominikdorn.javavienna.portal.usecase.speaker;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

public interface SaveSpeakerUseCase {
    Result execute(Input input);
    
    record Input(SpeakerRecord speaker) {}
    
    record Result(boolean success, String errorMessage, SpeakerRecord savedSpeaker) {
        public static Result createSuccess(SpeakerRecord savedSpeaker) {
            return new Result(true, null, savedSpeaker);
        }
        
        public static Result createFailure(String errorMessage) {
            return new Result(false, errorMessage, null);
        }
    }
}