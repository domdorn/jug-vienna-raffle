package com.dominikdorn.javavienna.portal.usecase.cfp.impl;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpSpeakerProfileRecord;
import com.dominikdorn.javavienna.portal.port.out.CfpSpeakerProfilePort;
import com.dominikdorn.javavienna.portal.usecase.cfp.ManageSpeakerProfileUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@Transactional
public class ManageSpeakerProfileUseCaseImpl implements ManageSpeakerProfileUseCase {
    
    private static final Logger logger = LoggerFactory.getLogger(ManageSpeakerProfileUseCaseImpl.class);
    
    private final CfpSpeakerProfilePort speakerProfilePort;
    
    public ManageSpeakerProfileUseCaseImpl(CfpSpeakerProfilePort speakerProfilePort) {
        this.speakerProfilePort = speakerProfilePort;
    }
    
    @Override
    public CfpSpeakerProfileRecord saveProfile(CfpSpeakerProfileRecord profile) {
        logger.info("Saving speaker profile for user: {}", profile.userId());
        
        // Validate required fields
        if (profile.userId() == null || profile.userId().isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (profile.name() == null || profile.name().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (profile.email() == null || profile.email().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (profile.bio() == null || profile.bio().isBlank()) {
            throw new IllegalArgumentException("Bio is required");
        }
        
        // Check if profile already exists for this user
        Optional<CfpSpeakerProfileRecord> existingProfile = speakerProfilePort.findByUserId(profile.userId());
        
        CfpSpeakerProfileRecord profileToSave;
        if (existingProfile.isPresent()) {
            // Update existing profile
            CfpSpeakerProfileRecord existing = existingProfile.get();
            profileToSave = new CfpSpeakerProfileRecord(
                existing.id(),
                profile.userId(),
                profile.name(),
                profile.email(),
                profile.bio(),
                profile.githubHandle(),
                profile.linkedinUrl(),
                profile.twitterHandle(),
                profile.profilePicUrl(),
                existing.speakerId(), // Preserve speaker ID if already linked
                existing.createdAt(),
                OffsetDateTime.now()
            );
        } else {
            // Create new profile
            profileToSave = new CfpSpeakerProfileRecord(
                null,
                profile.userId(),
                profile.name(),
                profile.email(),
                profile.bio(),
                profile.githubHandle(),
                profile.linkedinUrl(),
                profile.twitterHandle(),
                profile.profilePicUrl(),
                null, // No speaker ID yet
                OffsetDateTime.now(),
                OffsetDateTime.now()
            );
        }
        
        CfpSpeakerProfileRecord savedProfile = speakerProfilePort.save(profileToSave);
        logger.info("Speaker profile saved successfully with ID: {}", savedProfile.id());
        
        return savedProfile;
    }
    
    @Override
    public Optional<CfpSpeakerProfileRecord> getProfileByUserId(String userId) {
        logger.debug("Getting speaker profile for user: {}", userId);
        return speakerProfilePort.findByUserId(userId);
    }
    
    @Override
    public boolean hasProfile(String userId) {
        return speakerProfilePort.existsByUserId(userId);
    }
}