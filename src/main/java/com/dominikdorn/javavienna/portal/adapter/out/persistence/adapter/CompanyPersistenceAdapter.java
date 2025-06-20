package com.dominikdorn.javavienna.portal.adapter.out.persistence.adapter;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Company;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Speaker;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.SpeakerCompany;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.CompanyRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerCompanyRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.SpeakerRepository;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.port.out.CompanyPort;
import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SpeakerCompanyRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CompanyPersistenceAdapter implements CompanyPort {
    
    private final CompanyRepository companyRepository;
    private final SpeakerCompanyRepository speakerCompanyRepository;
    private final SpeakerRepository speakerRepository;
    private final EntityToDomainMapper mapper;
    
    @Override
    public CompanyRecord save(CompanyRecord company) {
        log.debug("Saving company: {}", company.name());
        
        Company entity;
        if (company.id() != null) {
            entity = companyRepository.findById(company.id())
                .map(existing -> mapper.updateCompanyEntity(existing, company))
                .orElse(mapper.toCompanyEntity(company));
        } else {
            entity = mapper.toCompanyEntity(company);
        }
        
        var saved = companyRepository.save(entity);
        log.info("Saved company with id: {}", saved.getId());
        
        return mapper.toCompanyRecord(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<CompanyRecord> findById(Long id) {
        log.debug("Finding company by id: {}", id);
        return companyRepository.findById(id)
            .map(mapper::toCompanyRecord);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CompanyRecord> findAll() {
        log.debug("Finding all companies");
        return companyRepository.findAllOrderByName().stream()
            .map(mapper::toCompanyRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<CompanyRecord> findByNameContaining(String searchTerm) {
        log.debug("Searching companies by name containing: {}", searchTerm);
        return companyRepository.findByNameContainingIgnoreCaseOrderByName(searchTerm).stream()
            .map(mapper::toCompanyRecord)
            .toList();
    }
    
    @Override
    public void deleteById(Long id) {
        log.info("Deleting company with id: {}", id);
        companyRepository.deleteById(id);
    }
    
    @Override
    public SpeakerCompanyRecord saveSpeakerCompany(SpeakerCompanyRecord speakerCompany) {
        log.debug("Saving speaker-company relationship");
        
        SpeakerCompany entity = mapper.toSpeakerCompanyEntity(speakerCompany);
        
        // Set speaker and company
        Speaker speaker = speakerRepository.findById(speakerCompany.speakerId())
            .orElseThrow(() -> new IllegalArgumentException("Speaker not found with id: " + speakerCompany.speakerId()));
        Company company = companyRepository.findById(speakerCompany.companyId())
            .orElseThrow(() -> new IllegalArgumentException("Company not found with id: " + speakerCompany.companyId()));
        
        entity.setSpeaker(speaker);
        entity.setCompany(company);
        
        // If this is marked as current, update any existing current relationships
        if (Boolean.TRUE.equals(speakerCompany.current())) {
            speakerCompanyRepository.findCurrentBySpeakerId(speakerCompany.speakerId())
                .ifPresent(existing -> {
                    existing.setCurrent(false);
                    existing.setEndDate(LocalDate.now());
                    speakerCompanyRepository.save(existing);
                });
        }
        
        var saved = speakerCompanyRepository.save(entity);
        log.info("Saved speaker-company relationship with id: {}", saved.getId());
        
        return mapper.toSpeakerCompanyRecord(saved);
    }
    
    @Override
    public void deleteSpeakerCompany(Long speakerCompanyId) {
        log.info("Deleting speaker-company relationship with id: {}", speakerCompanyId);
        speakerCompanyRepository.deleteById(speakerCompanyId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerCompanyRecord> findSpeakerCompaniesBySpeakerId(Long speakerId) {
        log.debug("Finding companies for speaker: {}", speakerId);
        return speakerCompanyRepository.findBySpeakerIdOrderByStartDateDesc(speakerId).stream()
            .map(mapper::toSpeakerCompanyRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerCompanyRecord> findSpeakerCompaniesByCompanyId(Long companyId) {
        log.debug("Finding speakers for company: {}", companyId);
        return speakerCompanyRepository.findByCompanyIdOrderByStartDateDesc(companyId).stream()
            .map(mapper::toSpeakerCompanyRecord)
            .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SpeakerCompanyRecord> findCurrentCompanyBySpeakerId(Long speakerId) {
        log.debug("Finding current company for speaker: {}", speakerId);
        return speakerCompanyRepository.findCurrentBySpeakerId(speakerId)
            .map(mapper::toSpeakerCompanyRecord);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SpeakerCompanyRecord> findCompanyBySpeakerIdAndDate(Long speakerId, LocalDate date) {
        log.debug("Finding company for speaker {} at date {}", speakerId, date);
        return speakerCompanyRepository.findBySpeakerIdAndDate(speakerId, date)
            .map(mapper::toSpeakerCompanyRecord);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SpeakerCompanyRecord> findCurrentSpeakersByCompanyId(Long companyId) {
        log.debug("Finding current speakers for company: {}", companyId);
        return speakerCompanyRepository.findCurrentByCompanyId(companyId).stream()
            .map(mapper::toSpeakerCompanyRecord)
            .toList();
    }
}