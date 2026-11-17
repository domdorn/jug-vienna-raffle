package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.speaker.SaveSpeakerUseCase;

@Service
@Transactional
public class SaveSpeakerUseCaseImpl implements SaveSpeakerUseCase {

  private final SpeakerWritePort speakerWritePort;

  public SaveSpeakerUseCaseImpl(SpeakerWritePort speakerWritePort) {
    this.speakerWritePort = speakerWritePort;
  }

  @Override
  public Result execute(Input input) {
    if (input.speaker() == null) {
      return Result.createFailure("Speaker cannot be null");
    }

    try {
      SpeakerRecord savedSpeaker = speakerWritePort.save(input.speaker());
      return Result.createSuccess(savedSpeaker);
    } catch (Exception e) {
      return Result.createFailure("Failed to save speaker: " + e.getMessage());
    }
  }
}
