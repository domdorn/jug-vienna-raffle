package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.port.in.CompanyApplicationService;
import com.dominikdorn.javavienna.portal.port.in.SponsorshipApplicationService;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.DisplaySponsorshipListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.dto.SponsorshipListAdminViewData;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.dto.SponsorshipListAdminViewData.SponsorshipAdminItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DisplaySponsorshipListUseCaseImpl implements DisplaySponsorshipListUseCase {
    
    private final SponsorshipApplicationService sponsorshipApplicationService;
    private final CompanyApplicationService companyApplicationService;
    
    public DisplaySponsorshipListUseCaseImpl(
            SponsorshipApplicationService sponsorshipApplicationService,
            CompanyApplicationService companyApplicationService) {
        this.sponsorshipApplicationService = sponsorshipApplicationService;
        this.companyApplicationService = companyApplicationService;
    }
    
    @Override
    public SponsorshipListAdminViewData execute() {
        List<SponsorshipRecord> sponsorships = sponsorshipApplicationService.getAllSponsorships();
        
        // Batch load all companies to avoid N+1 queries
        Map<Long, CompanyRecord> companyMap = loadCompanies(sponsorships);
        
        // Convert to admin items
        List<SponsorshipAdminItem> sponsorshipItems = sponsorships.stream()
            .map(sponsorship -> toAdminItem(sponsorship, companyMap.get(sponsorship.companyId())))
            .collect(Collectors.toList());
        
        // Count sponsorships by status
        int activeSponsorships = (int) sponsorshipItems.stream().filter(SponsorshipAdminItem::isActive).count();
        int pastSponsorships = (int) sponsorshipItems.stream().filter(SponsorshipAdminItem::isPast).count();
        int futureSponsorships = (int) sponsorshipItems.stream().filter(SponsorshipAdminItem::isFuture).count();
        
        return new SponsorshipListAdminViewData(
            sponsorshipItems,
            sponsorshipItems.size(),
            activeSponsorships,
            pastSponsorships,
            futureSponsorships
        );
    }
    
    private Map<Long, CompanyRecord> loadCompanies(List<SponsorshipRecord> sponsorships) {
        Map<Long, CompanyRecord> companyMap = new HashMap<>();
        
        sponsorships.stream()
            .map(SponsorshipRecord::companyId)
            .distinct()
            .forEach(companyId -> {
                companyApplicationService.getCompanyById(companyId)
                    .ifPresent(company -> companyMap.put(companyId, company));
            });
        
        return companyMap;
    }
    
    private SponsorshipAdminItem toAdminItem(SponsorshipRecord sponsorship, CompanyRecord company) {
        LocalDate now = LocalDate.now();
        boolean isActive = sponsorship.isActive();
        boolean isPast = sponsorship.isPast();
        boolean isFuture = sponsorship.fromDate() != null && sponsorship.fromDate().isAfter(now);
        
        return new SponsorshipAdminItem(
            sponsorship.id(),
            sponsorship.companyId(),
            company != null ? company.name() : "Unknown Company",
            company != null ? company.websiteUrl() : null,
            sponsorship.fromDate(),
            sponsorship.toDate(),
            sponsorship.sponsorshipLevel(),
            sponsorship.notes(),
            isActive,
            isPast,
            isFuture,
            sponsorship.createdAt(),
            sponsorship.updatedAt()
        );
    }
}