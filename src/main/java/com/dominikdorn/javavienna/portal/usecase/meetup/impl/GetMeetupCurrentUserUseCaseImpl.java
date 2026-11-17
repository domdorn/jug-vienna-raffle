package com.dominikdorn.javavienna.portal.usecase.meetup.impl;

import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetMeetupCurrentUserUseCase;

@Service
public class GetMeetupCurrentUserUseCaseImpl implements GetMeetupCurrentUserUseCase {

  private final MeetupClientPort meetupClientPort;

  public GetMeetupCurrentUserUseCaseImpl(MeetupClientPort meetupClientPort) {
    this.meetupClientPort = meetupClientPort;
  }

  @Override
  public String execute() {
    return meetupClientPort.getCurrentUser();
  }
}
