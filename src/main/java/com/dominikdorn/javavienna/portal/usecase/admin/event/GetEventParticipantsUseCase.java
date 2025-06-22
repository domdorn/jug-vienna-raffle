package com.dominikdorn.javavienna.portal.usecase.admin.event;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;
import com.dominikdorn.javavienna.portal.domain.model.ParticipantRecord;

import java.util.List;

public interface GetEventParticipantsUseCase {
    
    Result execute(Input input);
    
    record Input(
        String meetupEventId
    ) {}
    
    record Result(
        boolean success,
        String errorMessage,
        EventRecord event,
        List<ParticipantRecord> participants
    ) {
        public static Result success(EventRecord event, List<ParticipantRecord> participants) {
            return new Result(true, null, event, participants);
        }
        
        public static Result failure(String errorMessage) {
            return new Result(false, errorMessage, null, List.of());
        }
    }
}