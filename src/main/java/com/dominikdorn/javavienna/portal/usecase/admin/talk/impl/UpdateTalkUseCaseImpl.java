package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import java.time.Clock;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.UpdateTalkUseCase;

@Service
@Transactional
public class UpdateTalkUseCaseImpl implements UpdateTalkUseCase {

  private static final Logger logger = LoggerFactory.getLogger(UpdateTalkUseCaseImpl.class);

  private final TalkWritePort talkWritePort;
  private final SpeakerWritePort speakerWritePort;

  private final Clock clock;

  public UpdateTalkUseCaseImpl(
      TalkWritePort talkWritePort, SpeakerWritePort speakerWritePort, Clock clock) {
    this.talkWritePort = talkWritePort;
    this.speakerWritePort = speakerWritePort;
    this.clock = clock;
  }

  @Override
  public Result execute(Input input) {
    try {
      // Validate input
      if (input.id() == null) {
        return Result.createFailure("Talk ID is required");
      }

      if (input.title() == null || input.title().trim().isEmpty()) {
        return Result.createFailure("Talk title is required");
      }

      // Check if talk exists
      var existingTalk = talkWritePort.findById(input.id());
      if (existingTalk.isEmpty()) {
        return Result.createFailure("Talk not found with ID: " + input.id());
      }

      var talk = existingTalk.get();

      // Validate speakers if provided
      if (input.speakerIds() != null && !input.speakerIds().isEmpty()) {
        var speakers = speakerWritePort.findByIds(input.speakerIds());
        if (speakers.size() != input.speakerIds().size()) {
          return Result.createFailure("One or more speakers not found");
        }
      }

      // Get event ID for the talk
      Long eventId = talkWritePort.findEventIdForTalk(talk.id());
      if (eventId == null) {
        return Result.createFailure("Could not find event for talk");
      }

      // Create updated talk record
      TalkRecord updatedTalk =
          new TalkRecord(
              talk.id(),
              input.title().trim(),
              input.description(),
              talk.durationMinutes(),
              talk.orderIndex(),
              input.speakerIds() != null ? input.speakerIds() : talk.speakerIds(),
              talk.talkLanguage(),
              talk.slidesLanguage(),
              talk.createdAt(),
              LocalDateTime.now(clock),
              input.resources() != null ? input.resources() : talk.resources());

      // Save the updated talk
      TalkRecord savedTalk = talkWritePort.update(updatedTalk, eventId);

      // Speaker associations are already handled in the update method

      logger.info("Updated talk '{}' with ID: {}", savedTalk.title(), savedTalk.id());

      return Result.createSuccess(savedTalk);

    } catch (Exception e) {
      logger.error("Error updating talk with ID: {}", input.id(), e);
      return Result.createFailure("Failed to update talk: " + e.getMessage());
    }
  }
}
