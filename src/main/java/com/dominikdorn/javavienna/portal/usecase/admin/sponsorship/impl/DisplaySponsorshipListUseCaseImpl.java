package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.CompanyRecord;
import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;
import com.dominikdorn.javavienna.portal.port.out.CompanyPort;
import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.DisplaySponsorshipListUseCase;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.dto.SponsorshipListAdminViewData;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.dto.SponsorshipListAdminViewData.SponsorshipAdminItem;

@Service
@Transactional(readOnly = true)
public class DisplaySponsorshipListUseCaseImpl implements DisplaySponsorshipListUseCase {

  private final SponsorshipPort sponsorshipPort;
  private final CompanyPort companyPort;
  private final Clock clock;

  public DisplaySponsorshipListUseCaseImpl(
      SponsorshipPort sponsorshipPort, CompanyPort companyPort, Clock clock) {
    this.sponsorshipPort = sponsorshipPort;
    this.companyPort = companyPort;
    this.clock = clock;
  }

  @Override
  public SponsorshipListAdminViewData execute() {
    List<SponsorshipRecord> sponsorships = sponsorshipPort.findAll();

    // Batch load all companies to avoid N+1 queries
    Map<Long, CompanyRecord> companyMap = loadCompanies(sponsorships);

    // Convert to admin items
    List<SponsorshipAdminItem> sponsorshipItems =
        sponsorships.stream()
            .map(sponsorship -> toAdminItem(sponsorship, companyMap.get(sponsorship.companyId())))
            .collect(Collectors.toList());

    // Count sponsorships by status
    int activeSponsorships =
        (int) sponsorshipItems.stream().filter(SponsorshipAdminItem::isActive).count();
    int pastSponsorships =
        (int) sponsorshipItems.stream().filter(SponsorshipAdminItem::isPast).count();
    int futureSponsorships =
        (int) sponsorshipItems.stream().filter(SponsorshipAdminItem::isFuture).count();

    return new SponsorshipListAdminViewData(
        sponsorshipItems,
        sponsorshipItems.size(),
        activeSponsorships,
        pastSponsorships,
        futureSponsorships);
  }

  private Map<Long, CompanyRecord> loadCompanies(List<SponsorshipRecord> sponsorships) {
    Map<Long, CompanyRecord> companyMap = new HashMap<>();

    sponsorships.stream()
        .map(SponsorshipRecord::companyId)
        .distinct()
        .forEach(
            companyId -> {
              companyPort
                  .findById(companyId)
                  .ifPresent(company -> companyMap.put(companyId, company));
            });

    return companyMap;
  }

  private SponsorshipAdminItem toAdminItem(SponsorshipRecord sponsorship, CompanyRecord company) {
    LocalDate now = LocalDate.now(clock);
    boolean isActive = sponsorship.isActive(clock);
    boolean isPast = sponsorship.isPast(clock);
    boolean isFuture = sponsorship.fromDate() != null && sponsorship.fromDate().isAfter(now);

    return new SponsorshipAdminItem(
        sponsorship.id(),
        sponsorship.companyId(),
        company != null ? company.name() : "Unknown Company",
        company != null ? company.websiteUrl() : null,
        company != null ? company.logoUrl() : null,
        company != null ? company.logoImageUuid() : null,
        sponsorship.fromDate(),
        sponsorship.toDate(),
        sponsorship.sponsorshipLevel(),
        sponsorship.notes(),
        isActive,
        isPast,
        isFuture,
        sponsorship.createdAt(),
        sponsorship.updatedAt());
  }
}
