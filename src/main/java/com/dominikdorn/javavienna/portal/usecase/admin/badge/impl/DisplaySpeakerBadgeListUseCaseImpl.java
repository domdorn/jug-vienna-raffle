package com.dominikdorn.javavienna.portal.usecase.admin.badge.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.SpeakerBadgeRecord;
import com.dominikdorn.javavienna.portal.port.out.SpeakerBadgePort;
import com.dominikdorn.javavienna.portal.usecase.admin.badge.DisplaySpeakerBadgeListUseCase;

@Service
@Transactional(readOnly = true)
public class DisplaySpeakerBadgeListUseCaseImpl implements DisplaySpeakerBadgeListUseCase {

  private final SpeakerBadgePort speakerBadgePort;

  public DisplaySpeakerBadgeListUseCaseImpl(SpeakerBadgePort speakerBadgePort) {
    this.speakerBadgePort = speakerBadgePort;
  }

  @Override
  public List<SpeakerBadgeRecord> execute() {
    return speakerBadgePort.findAll();
  }
}
