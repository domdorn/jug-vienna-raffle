package com.dominikdorn.javavienna.portal.usecase.speaker;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

import java.util.List;

public interface GetAllActiveSpeakersUseCase {
    
    List<SpeakerRecord> execute();
}