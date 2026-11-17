package com.dominikdorn.javavienna.portal.usecase.company.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompaniesForSpeakerUseCase;

@Service
@Transactional(readOnly = true)
public class GetCompaniesForSpeakerUseCaseImpl implements GetCompaniesForSpeakerUseCase {

  private final CompanyWritePort companyWritePort;

  public GetCompaniesForSpeakerUseCaseImpl(CompanyWritePort companyWritePort) {
    this.companyWritePort = companyWritePort;
  }

  @Override
  public List<SpeakerCompanyRecord> execute(Long speakerId) {
    return companyWritePort.findSpeakerCompaniesBySpeakerId(speakerId);
  }
}
