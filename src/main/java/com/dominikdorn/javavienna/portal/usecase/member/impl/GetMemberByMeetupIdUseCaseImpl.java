package com.dominikdorn.javavienna.portal.usecase.member.impl;

import com.dominikdorn.javavienna.portal.domain.model.MemberFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;
import com.dominikdorn.javavienna.portal.port.out.MemberPort;
import com.dominikdorn.javavienna.portal.usecase.member.GetMemberByMeetupIdUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetMemberByMeetupIdUseCaseImpl implements GetMemberByMeetupIdUseCase {
    
    private final MemberPort memberPort;
    
    @Override
    public Optional<MemberFormRecord> execute(String meetupId) {
        return memberPort.getMemberByMeetupId(meetupId)
                .map(this::memberRecordToFormRecord);
    }
    
    private MemberFormRecord memberRecordToFormRecord(MemberRecord record) {
        return new MemberFormRecord(
            record.id(),
            record.meetupId(),
            record.name(),
            record.email(),
            record.lastUpdated()
        );
    }
}