package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CompanyApplicationService {

    Optional<CompanyRecord> getCompanyById(Long id);

    List<CompanyRecord> getAllCompanies();

    // Speaker-Company relationship methods
    SpeakerCompanyRecord addSpeakerToCompany(Long speakerId, Long companyId, String jobTitle,
                                           LocalDate startDate, LocalDate endDate);

    void removeSpeakerFromCompany(Long speakerCompanyId);

    List<SpeakerCompanyRecord> getCompaniesForSpeaker(Long speakerId);

    List<SpeakerCompanyRecord> getCurrentSpeakersForCompany(Long companyId);

    List<SpeakerCompanyRecord> getAllSpeakersForCompany(Long companyId);

}