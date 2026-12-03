package com.dominikdorn.javavienna.portal.usecase.admin.speaker.impl;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.SetSpeakerLinksUseCase;

@Service
@Transactional
public class SetSpeakerLinksUseCaseImpl implements SetSpeakerLinksUseCase {

  private final SpeakerWritePort speakerWritePort;
  private final Clock clock;

  public SetSpeakerLinksUseCaseImpl(SpeakerWritePort speakerWritePort, Clock clock) {
    this.speakerWritePort = speakerWritePort;
    this.clock = clock;
  }

  @Override
  public Result execute(Input input) {
    if (input.speakerId() == null) {
      return Result.failure("speakerId is required");
    }
    Optional<SpeakerRecord> existing = speakerWritePort.findById(input.speakerId());
    if (existing.isEmpty()) {
      return Result.failure("Speaker not found with ID: " + input.speakerId());
    }
    SpeakerRecord s = existing.get();
    SpeakerRecord updated =
        new SpeakerRecord(
            s.id(),
            s.name(),
            s.bio(),
            s.profilePicUrl(),
            s.profileImageUuid(),
            orKeep(input.linkedinUrl(), s.linkedinUrl()),
            orKeep(input.twitterHandle(), s.twitterHandle()),
            orKeep(input.githubHandle(), s.githubHandle()),
            orKeep(input.websiteUrl(), s.websiteUrl()),
            s.active(),
            s.createdAt(),
            LocalDateTime.now(clock));
    speakerWritePort.update(updated);
    return Result.ok();
  }

  private static String orKeep(String provided, String current) {
    return provided != null ? provided : current;
  }
}
