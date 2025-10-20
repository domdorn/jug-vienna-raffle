package com.dominikdorn.javavienna.portal.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.SponsorshipRecord;

public interface SponsorshipPort {

  SponsorshipRecord save(SponsorshipRecord sponsorship);

  Optional<SponsorshipRecord> findById(Long id);

  List<SponsorshipRecord> findAll();

  List<SponsorshipRecord> findByCompanyId(Long companyId);

  List<SponsorshipRecord> findActiveByCompanyIdAndDate(Long companyId, LocalDate date);

  List<SponsorshipRecord> findCurrentSponsors();

  List<SponsorshipRecord> findPastSponsors();

  List<Long> findAllSponsoredCompanyIds();

  List<SponsorshipRecord> findActiveOnDate(LocalDate date);

  void deleteById(Long id);
}
