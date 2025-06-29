package com.dominikdorn.javavienna.portal.usecase.member.impl;

import com.dominikdorn.javavienna.portal.domain.model.MemberFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;
import com.dominikdorn.javavienna.portal.port.out.MemberPort;
import com.dominikdorn.javavienna.portal.usecase.member.SaveMemberUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SaveMemberUseCaseImpl implements SaveMemberUseCase {
    
    private final MemberPort memberPort;
    
    @Override
    public MemberFormRecord execute(MemberFormRecord memberForm) {
        MemberRecord memberRecord = formRecordToMemberRecord(memberForm);
        MemberRecord savedMember = memberPort.saveMember(memberRecord);
        return memberRecordToFormRecord(savedMember);
    }
    
    private MemberRecord formRecordToMemberRecord(MemberFormRecord form) {
        return new MemberRecord(
            form.id(),
            form.meetupId(),
            form.name(),
            form.email(),
            null, // photoUrl - not editable via form
            form.lastUpdated()
        );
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