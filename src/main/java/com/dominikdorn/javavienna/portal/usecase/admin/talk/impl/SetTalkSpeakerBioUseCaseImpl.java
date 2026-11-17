package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.TalkSpeakerBioPort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.SetTalkSpeakerBioUseCase;

@Service
@Transactional
public class SetTalkSpeakerBioUseCaseImpl implements SetTalkSpeakerBioUseCase {

  private static final Logger logger = LoggerFactory.getLogger(SetTalkSpeakerBioUseCaseImpl.class);

  private final TalkWritePort talkWritePort;
  private final TalkSpeakerBioPort talkSpeakerBioPort;

  public SetTalkSpeakerBioUseCaseImpl(
      TalkWritePort talkWritePort, TalkSpeakerBioPort talkSpeakerBioPort) {
    this.talkWritePort = talkWritePort;
    this.talkSpeakerBioPort = talkSpeakerBioPort;
  }

  @Override
  public Result execute(Input input) {
    try {
      if (input.talkId() == null || input.speakerId() == null) {
        return Result.failure("Talk ID and speaker ID are required");
      }

      if (talkWritePort.findById(input.talkId()).isEmpty()) {
        return Result.failure("Talk not found with ID: " + input.talkId());
      }

      if (!talkWritePort.getSpeakerIds(input.talkId()).contains(input.speakerId())) {
        return Result.failure(
            "Speaker " + input.speakerId() + " is not assigned to talk " + input.talkId());
      }

      boolean clear = input.bio() == null || input.bio().isBlank();
      if (clear) {
        talkSpeakerBioPort.clearBio(input.talkId(), input.speakerId());
        logger.info(
            "Cleared per-talk bio for speaker {} on talk {}", input.speakerId(), input.talkId());
        return Result.wasCleared();
      }

      talkSpeakerBioPort.setBio(input.talkId(), input.speakerId(), input.bio().trim());
      logger.info("Set per-talk bio for speaker {} on talk {}", input.speakerId(), input.talkId());
      return Result.wasSet();

    } catch (Exception e) {
      logger.error(
          "Error setting per-talk bio for speaker {} on talk {}",
          input.speakerId(),
          input.talkId(),
          e);
      return Result.failure("Failed to set per-talk bio: " + e.getMessage());
    }
  }
}
