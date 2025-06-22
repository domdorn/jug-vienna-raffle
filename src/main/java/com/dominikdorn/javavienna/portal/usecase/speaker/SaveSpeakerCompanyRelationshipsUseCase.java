package com.dominikdorn.javavienna.portal.usecase.speaker;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import java.util.List;

public interface SaveSpeakerCompanyRelationshipsUseCase {
    void execute(Input input);
    
    record Input(Long speakerId, List<SpeakerCompanyRecord> relationships) {}
}