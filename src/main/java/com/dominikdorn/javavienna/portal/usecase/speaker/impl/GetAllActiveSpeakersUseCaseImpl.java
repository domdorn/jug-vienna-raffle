package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetAllActiveSpeakersUseCase;

@Service
@Transactional(readOnly = true)
public class GetAllActiveSpeakersUseCaseImpl implements GetAllActiveSpeakersUseCase {

  private final SpeakerWritePort speakerWritePort;

  public GetAllActiveSpeakersUseCaseImpl(SpeakerWritePort speakerWritePort) {
    this.speakerWritePort = speakerWritePort;
  }

  @Override
  public List<SpeakerRecord> execute() {
    return speakerWritePort.findAllActive();
  }
}
