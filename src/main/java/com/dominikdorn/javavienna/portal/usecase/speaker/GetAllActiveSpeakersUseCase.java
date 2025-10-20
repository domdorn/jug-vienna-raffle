package com.dominikdorn.javavienna.portal.usecase.speaker;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

public interface GetAllActiveSpeakersUseCase {

  List<SpeakerRecord> execute();
}
