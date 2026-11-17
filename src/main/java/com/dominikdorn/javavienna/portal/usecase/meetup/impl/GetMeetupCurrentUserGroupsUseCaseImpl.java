package com.dominikdorn.javavienna.portal.usecase.meetup.impl;

import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetMeetupCurrentUserGroupsUseCase;

@Service
public class GetMeetupCurrentUserGroupsUseCaseImpl implements GetMeetupCurrentUserGroupsUseCase {

  private final MeetupClientPort meetupClientPort;

  public GetMeetupCurrentUserGroupsUseCaseImpl(MeetupClientPort meetupClientPort) {
    this.meetupClientPort = meetupClientPort;
  }

  @Override
  public String execute() {
    return meetupClientPort.getCurrentUserGroups();
  }
}
