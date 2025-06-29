package com.dominikdorn.javavienna.portal.usecase.cfp.impl;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalRecord;
import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpSpeakerProfileRecord;
import com.dominikdorn.javavienna.portal.port.out.CfpProposalPort;
import com.dominikdorn.javavienna.portal.port.out.CfpSpeakerProfilePort;
import com.dominikdorn.javavienna.portal.usecase.cfp.ViewCfpDashboardUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ViewCfpDashboardUseCaseImpl implements ViewCfpDashboardUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(ViewCfpDashboardUseCaseImpl.class);
    
    private final CfpSpeakerProfilePort speakerProfilePort;
    private final CfpProposalPort proposalPort;
    
    public ViewCfpDashboardUseCaseImpl(
            CfpSpeakerProfilePort speakerProfilePort,
            CfpProposalPort proposalPort) {
        this.speakerProfilePort = speakerProfilePort;
        this.proposalPort = proposalPort;
    }
    
    @Override
    public DashboardData getDashboardData(String userId) {
        logger.debug("Loading dashboard data for user: {}", userId);
        
        // Find speaker profile by user ID
        CfpSpeakerProfileRecord speakerProfile = speakerProfilePort.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("No speaker profile found. Please create a speaker profile first."));
        
        // Load all proposals for this speaker
        List<CfpProposalRecord> proposals = proposalPort.findBySpeakerProfileId(speakerProfile.id());
        
        logger.info("Loaded {} proposals for speaker {}", proposals.size(), speakerProfile.name());
        
        return new DashboardData(speakerProfile, proposals);
    }
}