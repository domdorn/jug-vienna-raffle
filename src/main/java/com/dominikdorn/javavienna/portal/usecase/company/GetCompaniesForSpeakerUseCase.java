package com.dominikdorn.javavienna.portal.usecase.company;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;

import java.util.List;

public interface GetCompaniesForSpeakerUseCase {
    
    List<SpeakerCompanyRecord> execute(Long speakerId);
}