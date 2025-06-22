package com.dominikdorn.javavienna.portal.usecase.speaker;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

import java.util.Optional;

public interface GetSpeakerByIdUseCase {
    
    Optional<SpeakerRecord> execute(Input input);
    
    record Input(
        Long speakerId
    ) {}
}