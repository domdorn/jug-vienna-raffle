package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetSpeakerByIdUseCase;

@Service
@Transactional(readOnly = true)
public class GetSpeakerByIdUseCaseImpl implements GetSpeakerByIdUseCase {

  private final SpeakerWritePort speakerWritePort;

  public GetSpeakerByIdUseCaseImpl(SpeakerWritePort speakerWritePort) {
    this.speakerWritePort = speakerWritePort;
  }

  @Override
  public Optional<SpeakerRecord> execute(Input input) {
    if (input.speakerId() == null) {
      return Optional.empty();
    }
    return speakerWritePort.findById(input.speakerId());
  }
}
