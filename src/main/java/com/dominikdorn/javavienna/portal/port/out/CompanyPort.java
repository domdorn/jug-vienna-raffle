package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CompanyPort {
    
    CompanyRecord save(CompanyRecord company);
    
    Optional<CompanyRecord> findById(Long id);
    
    List<CompanyRecord> findAll();
    
    List<CompanyRecord> findByNameContaining(String searchTerm);
    
    boolean deleteById(Long id);
    
    // Speaker-Company relationship methods
    SpeakerCompanyRecord saveSpeakerCompany(SpeakerCompanyRecord speakerCompany);
    
    void deleteSpeakerCompany(Long speakerCompanyId);
    
    List<SpeakerCompanyRecord> findSpeakerCompaniesBySpeakerId(Long speakerId);
    
    List<SpeakerCompanyRecord> findSpeakerCompaniesByCompanyId(Long companyId);
    
    Optional<SpeakerCompanyRecord> findCurrentCompanyBySpeakerId(Long speakerId);
    
    Optional<SpeakerCompanyRecord> findCompanyBySpeakerIdAndDate(Long speakerId, LocalDate date);
    
    List<SpeakerCompanyRecord> findCurrentSpeakersByCompanyId(Long companyId);
}