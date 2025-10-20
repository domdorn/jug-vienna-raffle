package com.dominikdorn.javavienna.portal.usecase.speaker;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;

public interface GetSpeakersByIdsUseCase {

  List<SpeakerRecord> execute(Input input);

  record Input(List<Long> speakerIds) {}
}
