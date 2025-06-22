package com.dominikdorn.javavienna.portal.usecase.participant;

import com.dominikdorn.javavienna.portal.domain.model.EventRecord;

public interface ImportEventUseCase {
    
    EventRecord execute(String meetupId);
}