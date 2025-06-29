package com.dominikdorn.javavienna.portal.port.out;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalAvailabilityRecord;

import java.util.List;
import java.util.Optional;

public interface CfpProposalAvailabilityPort {
    CfpProposalAvailabilityRecord save(CfpProposalAvailabilityRecord availability);
    List<CfpProposalAvailabilityRecord> saveAll(List<CfpProposalAvailabilityRecord> availabilities);
    Optional<CfpProposalAvailabilityRecord> findByProposalAndDate(Long proposalId, Long eventDateId);
    List<CfpProposalAvailabilityRecord> findByProposalId(Long proposalId);
    List<CfpProposalAvailabilityRecord> findByEventDateId(Long eventDateId);
    void deleteByProposalId(Long proposalId);
    void deleteByEventDateId(Long eventDateId);
}