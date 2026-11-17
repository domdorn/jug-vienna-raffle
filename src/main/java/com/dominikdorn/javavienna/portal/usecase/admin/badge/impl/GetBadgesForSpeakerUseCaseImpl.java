package com.dominikdorn.javavienna.portal.usecase.admin.badge.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.GetBadgesForSpeakerUseCase;

@Service
@Transactional(readOnly = true)
public class GetBadgesForSpeakerUseCaseImpl implements GetBadgesForSpeakerUseCase {

  private final SpeakerBadgePort speakerBadgePort;

  public GetBadgesForSpeakerUseCaseImpl(SpeakerBadgePort speakerBadgePort) {
    this.speakerBadgePort = speakerBadgePort;
  }

  @Override
  public List<SpeakerBadgeRecord> execute(Input input) {
    if (input.speakerId() == null) {
      return List.of();
    }

    return speakerBadgePort.findBySpeakerId(input.speakerId());
  }
}
