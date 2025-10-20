package com.dominikdorn.javavienna.portal.usecase.meetup.impl;

import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.usecase.meetup.GetMeetupCurrentUserInGroupUseCase;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GetMeetupCurrentUserInGroupUseCaseImpl implements GetMeetupCurrentUserInGroupUseCase {

  private final MeetupClientPort meetupClientPort;

  @Override
  public String execute() {
    return meetupClientPort.getCurrentUserInGroup();
  }
}
