package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.SyncEventMembersUseCase;

@Service
@Transactional
public class SyncEventMembersUseCaseImpl implements SyncEventMembersUseCase {

  private final MeetupPort meetupPort;

  public SyncEventMembersUseCaseImpl(MeetupPort meetupPort) {
    this.meetupPort = meetupPort;
  }

  @Override
  public int execute(Long eventId) {
    return meetupPort.syncEventMembers(eventId);
  }

  @Override
  public int executeByMeetupId(String meetupId) {
    return meetupPort.syncEventMembersByMeetupId(meetupId);
  }
}
