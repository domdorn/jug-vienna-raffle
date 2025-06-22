package com.dominikdorn.javavienna.portal.usecase.admin.event;

import com.dominikdorn.javavienna.portal.domain.model.EventDraftRecord;

public interface GenerateEventDescriptionUseCase {
    
    Result execute(Input input);
    
    record Input(
        Long eventId
    ) {}
    
    record Result(
        boolean success,
        String errorMessage,
        String generatedDescription
    ) {
        public static Result success(String generatedDescription) {
            return new Result(true, null, generatedDescription);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, errorMessage, null);
        }
    }
}