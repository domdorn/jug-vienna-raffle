package com.dominikdorn.javavienna.portal.usecase.admin.badge;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;

import java.util.List;

public interface DisplaySpeakerBadgeListUseCase {
    
    List<SpeakerBadgeRecord> execute();
}