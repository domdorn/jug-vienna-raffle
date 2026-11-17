package com.dominikdorn.javavienna.portal.usecase.admin.talk.impl;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.port.out.TalkWritePort;
import com.dominikdorn.javavienna.portal.usecase.admin.talk.GetTalkByIdUseCase;

@Service
@Transactional(readOnly = true)
public class GetTalkByIdUseCaseImpl implements GetTalkByIdUseCase {

  private final TalkWritePort talkWritePort;

  public GetTalkByIdUseCaseImpl(TalkWritePort talkWritePort) {
    this.talkWritePort = talkWritePort;
  }

  @Override
  public Optional<TalkRecord> execute(Long talkId) {
    if (talkId == null) {
      return Optional.empty();
    }
    return talkWritePort.findById(talkId);
  }
}
