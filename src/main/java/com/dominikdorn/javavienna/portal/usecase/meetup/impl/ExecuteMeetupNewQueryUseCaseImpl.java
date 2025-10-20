package com.dominikdorn.javavienna.portal.usecase.meetup.impl;

import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.port.out.MeetupClientPort;
import com.dominikdorn.javavienna.portal.usecase.meetup.ExecuteMeetupNewQueryUseCase;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExecuteMeetupNewQueryUseCaseImpl implements ExecuteMeetupNewQueryUseCase {

  private final MeetupClientPort meetupClientPort;

  @Override
  public String execute(String query) {
    return meetupClientPort.executeNewQuery(query);
  }
}
