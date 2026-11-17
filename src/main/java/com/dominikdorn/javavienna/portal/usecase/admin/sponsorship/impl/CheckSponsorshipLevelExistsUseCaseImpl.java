package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.SponsorshipLevelPort;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.CheckSponsorshipLevelExistsUseCase;

@Service
@Transactional(readOnly = true)
public class CheckSponsorshipLevelExistsUseCaseImpl implements CheckSponsorshipLevelExistsUseCase {

  private final SponsorshipLevelPort sponsorshipLevelPort;

  public CheckSponsorshipLevelExistsUseCaseImpl(SponsorshipLevelPort sponsorshipLevelPort) {
    this.sponsorshipLevelPort = sponsorshipLevelPort;
  }

  @Override
  public boolean execute(Input input) {
    if (input.level() == null || input.level().isBlank()) {
      return false;
    }

    return sponsorshipLevelPort.exists(input.level().trim());
  }
}
