package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.speaker.CheckSpeakerNameExistsUseCase;

@Service
@Transactional(readOnly = true)
public class CheckSpeakerNameExistsUseCaseImpl implements CheckSpeakerNameExistsUseCase {

  private final SpeakerWritePort speakerWritePort;

  public CheckSpeakerNameExistsUseCaseImpl(SpeakerWritePort speakerWritePort) {
    this.speakerWritePort = speakerWritePort;
  }

  @Override
  public boolean execute(Input input) {
    if (input.name() == null || input.name().trim().isEmpty()) {
      return false;
    }

    if (input.excludeId() != null) {
      return speakerWritePort.existsByNameAndNotId(input.name(), input.excludeId());
    } else {
      return speakerWritePort.existsByName(input.name());
    }
  }
}
