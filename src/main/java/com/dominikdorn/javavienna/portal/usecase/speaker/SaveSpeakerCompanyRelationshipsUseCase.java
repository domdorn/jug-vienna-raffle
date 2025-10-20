package com.dominikdorn.javavienna.portal.usecase.speaker;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;

public interface SaveSpeakerCompanyRelationshipsUseCase {
  void execute(Input input);

  record Input(Long speakerId, List<SpeakerCompanyRecord> relationships) {}
}
