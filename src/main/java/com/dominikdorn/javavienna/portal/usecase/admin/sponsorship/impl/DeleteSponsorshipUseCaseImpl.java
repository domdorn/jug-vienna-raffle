package com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.impl;

import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.SponsorshipPort;
import com.dominikdorn.javavienna.portal.usecase.admin.sponsorship.DeleteSponsorshipUseCase;

@Service
@Transactional
public class DeleteSponsorshipUseCaseImpl implements DeleteSponsorshipUseCase {

  private final SponsorshipPort sponsorshipPort;
  private final Clock clock;

  public DeleteSponsorshipUseCaseImpl(SponsorshipPort sponsorshipPort, Clock clock) {
    this.sponsorshipPort = sponsorshipPort;
    this.clock = clock;
  }

  @Override
  public Result execute(Input input) {
    try {
      // Validate input
      if (input.sponsorshipId() == null) {
        return Result.deleteFailure("Sponsorship ID is required");
      }

      // Check if the sponsorship exists
      var sponsorshipOpt = sponsorshipPort.findById(input.sponsorshipId());
      if (sponsorshipOpt.isEmpty()) {
        return Result.deleteFailure("Sponsorship not found");
      }

      var sponsorship = sponsorshipOpt.get();

      // Check if sponsorship is currently active
      if (sponsorship.isActive(clock)) {
        return Result.deleteFailure(
            "Cannot delete an active sponsorship. Please update the end date first.");
      }

      // Delete the sponsorship
      sponsorshipPort.deleteById(input.sponsorshipId());

      return Result.deleteSuccess();
    } catch (Exception e) {
      return Result.deleteFailure("Failed to delete sponsorship: " + e.getMessage());
    }
  }
}
