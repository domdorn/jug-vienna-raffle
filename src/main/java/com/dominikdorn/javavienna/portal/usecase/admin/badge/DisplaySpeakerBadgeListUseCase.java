package com.dominikdorn.javavienna.portal.usecase.admin.badge;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;

public interface DisplaySpeakerBadgeListUseCase {

  List<SpeakerBadgeRecord> execute();
}
