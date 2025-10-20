package com.dominikdorn.javavienna.portal.usecase.member.impl;

import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.port.out.MemberPort;
import com.dominikdorn.javavienna.portal.usecase.member.CountMembersUseCase;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CountMembersUseCaseImpl implements CountMembersUseCase {

  private final MemberPort memberPort;

  @Override
  public int execute() {
    return memberPort.countMembers();
  }
}
