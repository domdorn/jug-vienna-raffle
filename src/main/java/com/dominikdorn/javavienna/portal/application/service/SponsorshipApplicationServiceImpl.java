package com.dominikdorn.javavienna.portal.application.service;

import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.port.in.SponsorshipApplicationService;
import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;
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
public class SponsorshipApplicationServiceImpl implements SponsorshipApplicationService {
    
    private final SponsorshipPort sponsorshipPort;
    
    @Override
    @Transactional
    public SponsorshipRecord saveSponsorship(SponsorshipRecord sponsorship) {
        log.debug("Saving sponsorship for company: {}", sponsorship.companyId());
        return sponsorshipPort.save(sponsorship);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SponsorshipRecord> getSponsorshipById(Long id) {
        log.debug("Getting sponsorship by id: {}", id);
        return sponsorshipPort.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SponsorshipRecord> getAllSponsorships() {
        log.debug("Getting all sponsorships");
        return sponsorshipPort.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SponsorshipRecord> getSponsorshipsByCompany(Long companyId) {
        log.debug("Getting sponsorships for company: {}", companyId);
        return sponsorshipPort.findByCompanyId(companyId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SponsorshipRecord> getCurrentSponsors() {
        log.debug("Getting current sponsors");
        return sponsorshipPort.findCurrentSponsors();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SponsorshipRecord> getPastSponsors() {
        log.debug("Getting past sponsors");
        return sponsorshipPort.findPastSponsors();
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isCompanyCurrentSponsor(Long companyId) {
        log.debug("Checking if company {} is current sponsor", companyId);
        List<SponsorshipRecord> activeSponsors = sponsorshipPort.findActiveByCompanyIdAndDate(companyId, LocalDate.now());
        return !activeSponsors.isEmpty();
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean wasCompanyEverSponsor(Long companyId) {
        log.debug("Checking if company {} was ever sponsor", companyId);
        List<SponsorshipRecord> sponsorships = sponsorshipPort.findByCompanyId(companyId);
        return !sponsorships.isEmpty();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SponsorshipRecord> getActiveSponsorshipsForCompany(Long companyId, LocalDate date) {
        log.debug("Getting active sponsorships for company {} on date {}", companyId, date);
        return sponsorshipPort.findActiveByCompanyIdAndDate(companyId, date);
    }
    
    @Override
    @Transactional
    public void deleteSponsorship(Long id) {
        log.debug("Deleting sponsorship: {}", id);
        sponsorshipPort.deleteById(id);
    }
}