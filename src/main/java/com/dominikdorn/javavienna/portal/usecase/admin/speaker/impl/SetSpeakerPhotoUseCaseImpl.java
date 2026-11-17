package com.dominikdorn.javavienna.portal.usecase.admin.speaker.impl;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerPhotoUseCase;

@Service
@Transactional
public class SetSpeakerPhotoUseCaseImpl implements SetSpeakerPhotoUseCase {

  private final SpeakerWritePort speakerWritePort;

  public SetSpeakerPhotoUseCaseImpl(SpeakerWritePort speakerWritePort) {
    this.speakerWritePort = speakerWritePort;
  }

  @Override
  public Result execute(Input input) {
    if (input.speakerId() == null || input.imageUuid() == null) {
      return Result.failure("speakerId and imageUuid are required");
    }
    Optional<SpeakerRecord> existing = speakerWritePort.findById(input.speakerId());
    if (existing.isEmpty()) {
      return Result.failure("Speaker not found with ID: " + input.speakerId());
    }
    SpeakerRecord s = existing.get();
    speakerWritePort.update(
        new SpeakerRecord(
            s.id(),
            s.name(),
            s.bio(),
            s.profilePicUrl(),
            input.imageUuid(),
            s.linkedinUrl(),
            s.twitterHandle(),
            s.githubHandle(),
            s.websiteUrl(),
            s.active(),
            s.createdAt(),
            LocalDateTime.now()));
    return Result.ok();
  }
}
