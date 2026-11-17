package com.dominikdorn.javavienna.portal.usecase.member.impl;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.dominikdorn.javavienna.portal.domain.model.MemberFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;
import com.dominikdorn.javavienna.portal.port.out.MemberPort;
import com.dominikdorn.javavienna.portal.usecase.member.GetMemberByIdUseCase;

@Service
public class GetMemberByIdUseCaseImpl implements GetMemberByIdUseCase {

  private final MemberPort memberPort;

  public GetMemberByIdUseCaseImpl(MemberPort memberPort) {
    this.memberPort = memberPort;
  }

  @Override
  public Optional<MemberFormRecord> execute(Long id) {
    return memberPort.getMemberById(id).map(this::memberRecordToFormRecord);
  }

  private MemberFormRecord memberRecordToFormRecord(MemberRecord record) {
    return new MemberFormRecord(
        record.id(), record.meetupId(), record.name(), record.email(), record.lastUpdated());
  }
}
