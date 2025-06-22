package com.dominikdorn.javavienna.portal.usecase.speaker;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

import java.util.List;

public interface GetSpeakersByIdsUseCase {
    
    List<SpeakerRecord> execute(Input input);
    
    record Input(
        List<Long> speakerIds
    ) {}
}