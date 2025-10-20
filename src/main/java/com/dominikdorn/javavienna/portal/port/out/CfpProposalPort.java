package com.dominikdorn.javavienna.portal.port.out;

import java.util.List;
import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalRecord;

public interface CfpProposalPort {
  CfpProposalRecord save(CfpProposalRecord proposal);

  Optional<CfpProposalRecord> findById(Long id);

  List<CfpProposalRecord> findBySpeakerProfileId(Long speakerProfileId);

  List<CfpProposalRecord> findByStatus(CfpProposalRecord.ProposalStatus status);

  List<CfpProposalRecord> findAll();

  void delete(Long id);
}
