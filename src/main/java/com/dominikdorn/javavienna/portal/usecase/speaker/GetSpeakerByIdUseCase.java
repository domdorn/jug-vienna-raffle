package com.dominikdorn.javavienna.portal.usecase.speaker;

import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

public interface GetSpeakerByIdUseCase {

  Optional<SpeakerRecord> execute(Input input);

  record Input(Long speakerId) {}
}
