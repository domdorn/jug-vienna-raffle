package com.dominikdorn.javavienna.portal.usecase.company.impl;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyWritePort;
import com.dominikdorn.javavienna.portal.usecase.company.GetCompaniesForSpeakerUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetCompaniesForSpeakerUseCaseImpl implements GetCompaniesForSpeakerUseCase {
    
    private final CompanyWritePort companyWritePort;
    
    @Override
    public List<SpeakerCompanyRecord> execute(Long speakerId) {
        return companyWritePort.findSpeakerCompaniesBySpeakerId(speakerId);
    }
}