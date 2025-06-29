package com.dominikdorn.javavienna.portal.usecase.cfp.impl;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpProposalRecord;
import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpSpeakerProfileRecord;
import com.dominikdorn.javavienna.portal.port.out.CfpProposalPort;
import com.dominikdorn.javavienna.portal.port.out.CfpSpeakerProfilePort;
import com.dominikdorn.javavienna.portal.usecase.cfp.SubmitCfpProposalUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@Transactional
public class SubmitCfpProposalUseCaseImpl implements SubmitCfpProposalUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(SubmitCfpProposalUseCaseImpl.class);
    
    private final CfpSpeakerProfilePort speakerProfilePort;
    private final CfpProposalPort proposalPort;
    
    public SubmitCfpProposalUseCaseImpl(
            CfpSpeakerProfilePort speakerProfilePort,
            CfpProposalPort proposalPort) {
        this.speakerProfilePort = speakerProfilePort;
        this.proposalPort = proposalPort;
    }
    
    @Override
    public CfpProposalRecord submitProposal(String userId, CfpProposalRecord proposal) {
        logger.info("Submitting proposal for user: {}", userId);
        
        // Find speaker profile by user ID
        CfpSpeakerProfileRecord speakerProfile = speakerProfilePort.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Speaker profile not found. Please create a speaker profile first."));
        
        // Create new proposal with speaker profile ID
        CfpProposalRecord newProposal = new CfpProposalRecord(
            null, // ID will be generated
            speakerProfile.id(),
            proposal.title(),
            proposal.abstractText(),
            proposal.description(),
            proposal.durationMinutes(),
            proposal.talkType(),
            proposal.difficultyLevel(),
            proposal.tags(),
            proposal.targetAudience(),
            proposal.prerequisites(),
            proposal.speakerNotes(),
            proposal.slidesUrl(),
            proposal.repoUrl(),
            CfpProposalRecord.ProposalStatus.SUBMITTED,
            null, // reviewNotes
            null, // reviewedBy
            null, // reviewedAt
            proposal.notificationDaysBefore(),
            OffsetDateTime.now(),
            OffsetDateTime.now()
        );
        
        CfpProposalRecord savedProposal = proposalPort.save(newProposal);
        logger.info("Proposal submitted successfully with ID: {}", savedProposal.id());
        
        return savedProposal;
    }
    
    @Override
    public CfpProposalRecord updateProposal(String userId, CfpProposalRecord proposal) {
        logger.info("Updating proposal {} for user: {}", proposal.id(), userId);
        
        if (proposal.id() == null) {
            throw new IllegalArgumentException("Proposal ID is required for updates");
        }
        
        // Find speaker profile by user ID
        CfpSpeakerProfileRecord speakerProfile = speakerProfilePort.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("Speaker profile not found."));
        
        // Verify the proposal belongs to this speaker
        CfpProposalRecord existingProposal = proposalPort.findById(proposal.id())
            .orElseThrow(() -> new IllegalArgumentException("Proposal not found with ID: " + proposal.id()));
        
        if (!existingProposal.cfpSpeakerProfileId().equals(speakerProfile.id())) {
            throw new IllegalArgumentException("Proposal does not belong to this speaker");
        }
        
        // Only allow updates if proposal is in SUBMITTED status
        if (existingProposal.status() != CfpProposalRecord.ProposalStatus.SUBMITTED) {
            throw new IllegalStateException("Cannot update proposal in status: " + existingProposal.status());
        }
        
        // Create updated proposal
        CfpProposalRecord updatedProposal = new CfpProposalRecord(
            proposal.id(),
            speakerProfile.id(),
            proposal.title(),
            proposal.abstractText(),
            proposal.description(),
            proposal.durationMinutes(),
            proposal.talkType(),
            proposal.difficultyLevel(),
            proposal.tags(),
            proposal.targetAudience(),
            proposal.prerequisites(),
            proposal.speakerNotes(),
            proposal.slidesUrl(),
            proposal.repoUrl(),
            existingProposal.status(), // Keep existing status
            existingProposal.reviewNotes(), // Keep existing review notes
            existingProposal.reviewedBy(), // Keep existing reviewer
            existingProposal.reviewedAt(), // Keep existing review date
            proposal.notificationDaysBefore(),
            existingProposal.createdAt(), // Keep original creation date
            OffsetDateTime.now()
        );
        
        CfpProposalRecord savedProposal = proposalPort.save(updatedProposal);
        logger.info("Proposal updated successfully with ID: {}", savedProposal.id());
        
        return savedProposal;
    }
}