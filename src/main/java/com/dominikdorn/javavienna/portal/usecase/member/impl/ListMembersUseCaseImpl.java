package com.dominikdorn.javavienna.portal.usecase.member.impl;

import com.dominikdorn.javavienna.portal.domain.model.MemberFilter;
import com.dominikdorn.javavienna.portal.domain.model.MemberFormRecord;
import com.dominikdorn.javavienna.portal.domain.model.MemberRecord;
import com.dominikdorn.javavienna.portal.port.out.MemberPort;
import com.dominikdorn.javavienna.portal.usecase.member.ListMembersUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ListMembersUseCaseImpl implements ListMembersUseCase {
    
    private final MemberPort memberPort;
    
    @Override
    public Page<MemberFormRecord> execute(Pageable pageable) {
        return memberPort.getAllMembers(pageable)
                .map(this::memberRecordToFormRecord);
    }
    
    @Override
    public Page<MemberFormRecord> execute(Pageable pageable, MemberFilter filter) {
        return memberPort.getMembers(pageable, filter)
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