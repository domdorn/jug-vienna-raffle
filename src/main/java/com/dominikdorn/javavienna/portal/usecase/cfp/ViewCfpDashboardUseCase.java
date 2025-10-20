package com.dominikdorn.javavienna.portal.usecase.cfp;

import java.util.List;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalRecord;
import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpSpeakerProfileRecord;

public interface ViewCfpDashboardUseCase {
  DashboardData getDashboardData(String userId);

  record DashboardData(CfpSpeakerProfileRecord speakerProfile, List<CfpProposalRecord> proposals) {}
}
