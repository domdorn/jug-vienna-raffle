package com.dominikdorn.javavienna.portal.usecase.speaker.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerWritePort;
import com.dominikdorn.javavienna.portal.usecase.speaker.GetSpeakersByIdsUseCase;

@Service
@Transactional(readOnly = true)
public class GetSpeakersByIdsUseCaseImpl implements GetSpeakersByIdsUseCase {

  private final SpeakerWritePort speakerWritePort;

  public GetSpeakersByIdsUseCaseImpl(SpeakerWritePort speakerWritePort) {
    this.speakerWritePort = speakerWritePort;
  }

  @Override
  public List<SpeakerRecord> execute(Input input) {
    if (input.speakerIds() == null || input.speakerIds().isEmpty()) {
      return List.of();
    }
    return speakerWritePort.findByIds(input.speakerIds());
  }
}
