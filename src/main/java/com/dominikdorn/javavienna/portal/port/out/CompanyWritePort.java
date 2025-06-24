package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import java.util.List;
import java.util.Optional;

/**
 * Port for company write operations using JDBI.
 */
public interface CompanyWritePort {
    
    /**
     * Save a new company.
     * @param company the company to save (id should be null)
     * @return the saved company with generated id
     */
    CompanyRecord save(CompanyRecord company);
    
    /**
     * Update an existing company.
     * @param company the company to update (id must not be null)
     * @return the updated company
     */
    CompanyRecord update(CompanyRecord company);
    
    /**
     * Delete a company by id.
     * @param companyId the id of the company to delete
     * @return true if deleted, false if not found
     */
    boolean deleteById(Long companyId);
    
    /**
     * Find a company by name.
     * @param name the exact name to search for
     * @return the company if found
     */
    Optional<CompanyRecord> findByName(String name);
    
    /**
     * Find a company by id.
     * @param id the company id
     * @return the company if found
     */
    Optional<CompanyRecord> findById(Long id);
    
    /**
     * Find all companies.
     * @return all companies
     */
    List<CompanyRecord> findAll();
    
    /**
     * Find companies by name containing the search term.
     * @param searchTerm the search term
     * @return list of matching companies
     */
    List<CompanyRecord> findByNameContaining(String searchTerm);
    
    /**
     * Check if a company name exists.
     * @param name the name to check
     * @return true if exists
     */
    boolean existsByName(String name);
    
    /**
     * Check if a company name exists excluding a specific id.
     * @param name the name to check
     * @param excludeId the id to exclude from the check
     * @return true if exists
     */
    boolean existsByNameAndNotId(String name, Long excludeId);
    
    /**
     * Find speaker companies by speaker id.
     * @param speakerId the speaker id
     * @return list of speaker company relationships
     */
    List<SpeakerCompanyRecord> findSpeakerCompaniesBySpeakerId(Long speakerId);
    
    /**
     * Find speaker companies by company id.
     * @param companyId the company id
     * @return list of speaker company relationships
     */
    List<SpeakerCompanyRecord> findSpeakerCompaniesByCompanyId(Long companyId);
    
    /**
     * Update speaker company relationships.
     * @param speakerId the speaker id
     * @param companyIds the company ids to associate with the speaker
     */
    void updateSpeakerCompanies(Long speakerId, List<Long> companyIds);
    
    /**
     * Save a speaker company relationship.
     * @param speakerCompany the speaker company relationship to save
     * @return the saved speaker company relationship
     */
    SpeakerCompanyRecord saveSpeakerCompany(SpeakerCompanyRecord speakerCompany);
    
    /**
     * Delete a speaker company relationship by id.
     * @param speakerCompanyId the id of the speaker company relationship to delete
     */
    void deleteSpeakerCompany(Long speakerCompanyId);
    
    /**
     * Find company by speaker id and date.
     * @param speakerId the speaker id
     * @param date the date to check
     * @return the speaker company relationship if found
     */
    Optional<SpeakerCompanyRecord> findCompanyBySpeakerIdAndDate(Long speakerId, java.time.LocalDate date);
}