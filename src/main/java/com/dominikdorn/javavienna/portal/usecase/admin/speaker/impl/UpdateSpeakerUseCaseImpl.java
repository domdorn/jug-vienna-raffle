package com.dominikdorn.javavienna.portal.usecase.admin.speaker.impl;

import java.time.Clock;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.speaker.UpdateSpeakerUseCase;

@Service
@Transactional
public class UpdateSpeakerUseCaseImpl implements UpdateSpeakerUseCase {

  private static final Logger logger = LoggerFactory.getLogger(UpdateSpeakerUseCaseImpl.class);

  private final SpeakerWritePort speakerWritePort;
  private final Clock clock;

  public UpdateSpeakerUseCaseImpl(SpeakerWritePort speakerWritePort, Clock clock) {
    this.speakerWritePort = speakerWritePort;
    this.clock = clock;
  }

  @Override
  public Result execute(Input input) {
    try {
      // Validate ID
      if (input.id() == null) {
        return Result.createFailure("Speaker ID is required");
      }

      // Validate required fields
      if (input.name() == null || input.name().trim().isEmpty()) {
        return Result.createFailure("Speaker name is required");
      }

      // Check if speaker exists
      var existingSpeaker = speakerWritePort.findById(input.id());
      if (existingSpeaker.isEmpty()) {
        return Result.createFailure("Speaker not found with ID: " + input.id());
      }

      // Check if another speaker with same name exists (excluding current speaker)
      if (speakerWritePort.existsByNameAndNotId(input.name().trim(), input.id())) {
        return Result.createFailure("Another speaker with this name already exists");
      }

      // Log input values
      logger.info(
          "Updating speaker {} with profileImageUuid: {}, profilePicUrl: {}",
          input.id(),
          input.profileImageUuid(),
          input.profilePicUrl());

      // Create updated speaker record
      SpeakerRecord updatedSpeaker =
          new SpeakerRecord(
              input.id(),
              input.name().trim(),
              input.bio(),
              input.profilePicUrl(),
              input.profileImageUuid(),
              input.linkedinUrl(),
              input.twitterHandle(),
              input.githubHandle(),
              input.websiteUrl(),
              input.active(),
              existingSpeaker.get().createdAt(),
              LocalDateTime.now(clock));

      // Update the speaker
      SpeakerRecord savedSpeaker = speakerWritePort.update(updatedSpeaker);

      logger.info(
          "Updated speaker with ID: {}, saved profileImageUuid: {}, saved profilePicUrl: {}",
          savedSpeaker.id(),
          savedSpeaker.profileImageUuid(),
          savedSpeaker.profilePicUrl());

      return Result.createSuccess(savedSpeaker);

    } catch (Exception e) {
      logger.error("Error updating speaker", e);
      return Result.createFailure("Failed to update speaker: " + e.getMessage());
    }
  }
}
