package com.dominikdorn.javavienna.portal.usecase.meetup.impl;

import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetMeetupCurrentUserInGroupUseCase;

@Service
public class GetMeetupCurrentUserInGroupUseCaseImpl implements GetMeetupCurrentUserInGroupUseCase {

  private final MeetupClientPort meetupClientPort;

  public GetMeetupCurrentUserInGroupUseCaseImpl(MeetupClientPort meetupClientPort) {
    this.meetupClientPort = meetupClientPort;
  }

  @Override
  public String execute() {
    return meetupClientPort.getCurrentUserInGroup();
  }
}
