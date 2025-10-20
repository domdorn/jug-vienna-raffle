package com.dominikdorn.javavienna.portal.usecase.cfp;

import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.cfp.CfpSpeakerProfileRecord;

public interface ManageSpeakerProfileUseCase {
  CfpSpeakerProfileRecord saveProfile(CfpSpeakerProfileRecord profile);

  Optional<CfpSpeakerProfileRecord> getProfileByUserId(String userId);

  boolean hasProfile(String userId);
}
