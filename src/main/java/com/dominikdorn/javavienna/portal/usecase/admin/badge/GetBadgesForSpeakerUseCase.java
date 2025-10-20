package com.dominikdorn.javavienna.portal.usecase.admin.badge;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;

public interface GetBadgesForSpeakerUseCase {

  List<SpeakerBadgeRecord> execute(Input input);

  record Input(Long speakerId) {}
}
