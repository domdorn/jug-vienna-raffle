package com.dominikdorn.javavienna.portal.usecase.member.impl;

import com.dominikdorn.javavienna.portal.port.out.MemberPort;
import com.dominikdorn.javavienna.portal.usecase.member.DeleteMemberUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteMemberUseCaseImpl implements DeleteMemberUseCase {
    
    private final MemberPort memberPort;
    
    @Override
    public void execute(Long id) {
        memberPort.deleteMember(id);
    }
}