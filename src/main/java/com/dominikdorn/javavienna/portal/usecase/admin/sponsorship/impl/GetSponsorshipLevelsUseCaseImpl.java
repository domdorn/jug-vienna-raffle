package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.SponsorshipLevelPort;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.GetSponsorshipLevelsUseCase;

@Service
@Transactional(readOnly = true)
public class GetSponsorshipLevelsUseCaseImpl implements GetSponsorshipLevelsUseCase {

  private final SponsorshipLevelPort sponsorshipLevelPort;

  public GetSponsorshipLevelsUseCaseImpl(SponsorshipLevelPort sponsorshipLevelPort) {
    this.sponsorshipLevelPort = sponsorshipLevelPort;
  }

  @Override
  public List<String> execute() {
    return sponsorshipLevelPort.findAll().stream().sorted().toList();
  }
}
