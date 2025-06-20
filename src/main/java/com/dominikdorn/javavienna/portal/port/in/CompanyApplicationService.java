package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CompanyApplicationService {
    
    CompanyRecord saveCompany(CompanyRecord company);
    
    Optional<CompanyRecord> getCompanyById(Long id);
    
    List<CompanyRecord> getAllCompanies();
    
    List<CompanyRecord> searchCompanies(String searchTerm);
    
    void deleteCompany(Long id);
    
    // Speaker-Company relationship methods
    SpeakerCompanyRecord addSpeakerToCompany(Long speakerId, Long companyId, String jobTitle,
                                           LocalDate startDate, LocalDate endDate);
    
    void removeSpeakerFromCompany(Long speakerCompanyId);
    
    List<SpeakerCompanyRecord> getSpeakerCompanyHistory(Long speakerId);
    
    List<SpeakerCompanyRecord> getCompaniesForSpeaker(Long speakerId);
    
    Optional<SpeakerCompanyRecord> getCurrentCompanyForSpeaker(Long speakerId);
    
    Optional<SpeakerCompanyRecord> getCompanyForSpeakerAtDate(Long speakerId, LocalDate date);
    
    List<SpeakerCompanyRecord> getCurrentSpeakersForCompany(Long companyId);
    
    List<SpeakerCompanyRecord> getAllSpeakersForCompany(Long companyId);
    
    // Complex queries
    record CompanyWithSpeakers(CompanyRecord company, List<SpeakerCompanyRecord> currentSpeakers) {}
    
    CompanyWithSpeakers getCompanyWithCurrentSpeakers(Long companyId);
}