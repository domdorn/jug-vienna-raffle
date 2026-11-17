package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.speaker.UpdateSpeakerBadgesUseCase;

@Service
@Transactional
public class UpdateSpeakerBadgesUseCaseImpl implements UpdateSpeakerBadgesUseCase {

  private final SpeakerWritePort speakerWritePort;

  public UpdateSpeakerBadgesUseCaseImpl(SpeakerWritePort speakerWritePort) {
    this.speakerWritePort = speakerWritePort;
  }

  @Override
  public void execute(Input input) {
    if (input.speakerId() != null && input.badgeIds() != null) {
      speakerWritePort.updateSpeakerBadges(input.speakerId(), input.badgeIds());
    }
  }
}
