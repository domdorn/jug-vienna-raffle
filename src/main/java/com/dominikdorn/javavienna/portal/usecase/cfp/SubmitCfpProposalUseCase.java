package com.dominikdorn.javavienna.portal.usecase.cfp;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalRecord;

public interface SubmitCfpProposalUseCase {
    CfpProposalRecord submitProposal(String userId, CfpProposalRecord proposal);
    CfpProposalRecord updateProposal(String userId, CfpProposalRecord proposal);
}