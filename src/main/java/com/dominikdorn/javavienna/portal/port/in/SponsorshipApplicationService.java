package com.dominikdorn.javavienna.portal.port.in;

import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SponsorshipApplicationService {
    
    // Methods below have been replaced by use cases and should be removed
    // - Use DisplaySponsorshipListUseCase instead of getAllSponsorships
    // - Use CreateSponsorshipUseCase instead of saveSponsorship
    // - Use UpdateSponsorshipUseCase instead of saveSponsorship for updates  
    // - Use DeleteSponsorshipUseCase instead of deleteSponsorship
    SponsorshipRecord saveSponsorship(SponsorshipRecord sponsorship);
    
    Optional<SponsorshipRecord> getSponsorshipById(Long id);
    
    List<SponsorshipRecord> getAllSponsorships();
    
    List<SponsorshipRecord> getSponsorshipsByCompany(Long companyId);
    
    List<SponsorshipRecord> getCurrentSponsors();
    
    List<SponsorshipRecord> getPastSponsors();
    
    boolean isCompanyCurrentSponsor(Long companyId);
    
    boolean wasCompanyEverSponsor(Long companyId);
    
    List<SponsorshipRecord> getActiveSponsorshipsForCompany(Long companyId, LocalDate date);
    
    void deleteSponsorship(Long id);
}