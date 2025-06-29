package com.dominikdorn.javavienna.portal.usecase.cfp;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpSpeakerProfileRecord;

import java.util.Optional;

public interface ManageSpeakerProfileUseCase {
    CfpSpeakerProfileRecord saveProfile(CfpSpeakerProfileRecord profile);
    Optional<CfpSpeakerProfileRecord> getProfileByUserId(String userId);
    boolean hasProfile(String userId);
}