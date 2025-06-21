package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.port.out.CompanyPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyApplicationServiceImpl implements CompanyApplicationService {

    private final CompanyPort companyPort;

    @Override
    @Transactional(readOnly = true)
    public Optional<CompanyRecord> getCompanyById(Long id) {
        log.debug("Getting company by id: {}", id);
        return companyPort.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyRecord> getAllCompanies() {
        log.debug("Getting all companies");
        return companyPort.findAll();
    }

    @Override
    @Transactional
    public SpeakerCompanyRecord addSpeakerToCompany(Long speakerId, Long companyId, String jobTitle,
                                                  LocalDate startDate, LocalDate endDate) {
        log.debug("Adding speaker {} to company {}", speakerId, companyId);

        Boolean current = endDate == null || endDate.isAfter(LocalDate.now());
        SpeakerCompanyRecord speakerCompany = SpeakerCompanyRecord.createNew(
            speakerId, companyId, startDate, endDate, jobTitle, current
        );

        return companyPort.saveSpeakerCompany(speakerCompany);
    }

    @Override
    @Transactional
    public void removeSpeakerFromCompany(Long speakerCompanyId) {
        log.debug("Removing speaker-company relationship: {}", speakerCompanyId);
        companyPort.deleteSpeakerCompany(speakerCompanyId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpeakerCompanyRecord> getCurrentSpeakersForCompany(Long companyId) {
        log.debug("Getting current speakers for company: {}", companyId);
        return companyPort.findCurrentSpeakersByCompanyId(companyId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpeakerCompanyRecord> getCompaniesForSpeaker(Long speakerId) {
        log.debug("Getting all companies for speaker: {}", speakerId);
        return companyPort.findSpeakerCompaniesBySpeakerId(speakerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpeakerCompanyRecord> getAllSpeakersForCompany(Long companyId) {
        log.debug("Getting all speakers for company: {}", companyId);
        return companyPort.findSpeakerCompaniesByCompanyId(companyId);
    }

}