package com.dominikdorn.javavienna.portal.port.out;

import java.util.List;
import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalAvailabilityRecord;

public interface CfpProposalAvailabilityPort {
  CfpProposalAvailabilityRecord save(CfpProposalAvailabilityRecord availability);

  List<CfpProposalAvailabilityRecord> saveAll(List<CfpProposalAvailabilityRecord> availabilities);

  Optional<CfpProposalAvailabilityRecord> findByProposalAndDate(Long proposalId, Long eventDateId);

  List<CfpProposalAvailabilityRecord> findByProposalId(Long proposalId);

  List<CfpProposalAvailabilityRecord> findByEventDateId(Long eventDateId);

  void deleteByProposalId(Long proposalId);

  void deleteByEventDateId(Long eventDateId);
}
