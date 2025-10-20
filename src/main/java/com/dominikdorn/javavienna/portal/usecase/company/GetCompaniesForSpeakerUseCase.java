package com.dominikdorn.javavienna.portal.usecase.company;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;

public interface GetCompaniesForSpeakerUseCase {

  List<SpeakerCompanyRecord> execute(Long speakerId);
}
