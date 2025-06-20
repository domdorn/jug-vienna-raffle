package com.dominikdorn.javavienna.portal.adapter.out.persistence;

import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Company;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.data.Sponsorship;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.mapper.EntityToDomainMapper;
import com.dominikdorn.javavienna.portal.adapter.out.persistence.repository.CompanyRepository;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class SponsorshipPersistenceAdapter implements SponsorshipPort {
    
    private final SponsorshipRepository sponsorshipRepository;
    private final CompanyRepository companyRepository;
    private final EntityToDomainMapper mapper;
    
    @Override
    public SponsorshipRecord save(SponsorshipRecord sponsorship) {
        log.debug("Saving sponsorship for company: {}", sponsorship.companyId());
        
        Sponsorship entity;
        if (sponsorship.id() != null) {
            entity = sponsorshipRepository.findById(sponsorship.id())
                .orElseThrow(() -> new IllegalArgumentException("Sponsorship not found with id: " + sponsorship.id()));
        } else {
            entity = new Sponsorship();
        }
        
        // Map fields
        Company company = companyRepository.findById(sponsorship.companyId())
            .orElseThrow(() -> new IllegalArgumentException("Company not found with id: " + sponsorship.companyId()));
        
        entity.setCompany(company);
        entity.setFromDate(sponsorship.fromDate());
        entity.setToDate(sponsorship.toDate());
        entity.setSponsorshipLevel(sponsorship.sponsorshipLevel());
        entity.setNotes(sponsorship.notes());
        
        Sponsorship saved = sponsorshipRepository.save(entity);
        return mapper.toSponsorshipRecord(saved);
    }
    
    @Override
    public Optional<SponsorshipRecord> findById(Long id) {
        log.debug("Finding sponsorship by id: {}", id);
        return sponsorshipRepository.findById(id)
            .map(mapper::toSponsorshipRecord);
    }
    
    @Override
    public List<SponsorshipRecord> findAll() {
        log.debug("Finding all sponsorships");
        return sponsorshipRepository.findAll().stream()
            .map(mapper::toSponsorshipRecord)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<SponsorshipRecord> findByCompanyId(Long companyId) {
        log.debug("Finding sponsorships for company: {}", companyId);
        return sponsorshipRepository.findByCompanyIdOrderByFromDateDesc(companyId).stream()
            .map(mapper::toSponsorshipRecord)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<SponsorshipRecord> findActiveByCompanyIdAndDate(Long companyId, LocalDate date) {
        log.debug("Finding active sponsorships for company {} on date {}", companyId, date);
        return sponsorshipRepository.findActiveByCompanyIdAndDate(companyId, date).stream()
            .map(mapper::toSponsorshipRecord)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<SponsorshipRecord> findCurrentSponsors() {
        log.debug("Finding current sponsors");
        return sponsorshipRepository.findCurrentSponsors().stream()
            .map(mapper::toSponsorshipRecord)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<SponsorshipRecord> findPastSponsors() {
        log.debug("Finding past sponsors");
        return sponsorshipRepository.findPastSponsors().stream()
            .map(mapper::toSponsorshipRecord)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Long> findAllSponsoredCompanyIds() {
        log.debug("Finding all sponsored company IDs");
        return sponsorshipRepository.findAllSponsoredCompanyIds();
    }
    
    @Override
    public void deleteById(Long id) {
        log.debug("Deleting sponsorship: {}", id);
        sponsorshipRepository.deleteById(id);
    }
}