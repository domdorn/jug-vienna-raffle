package com.dominikdorn.javavienna.portal.usecase.participant.impl;

import com.dominikdorn.javavienna.portal.port.out.MeetupPort;
import com.dominikdorn.javavienna.portal.usecase.participant.SyncEventMembersUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SyncEventMembersUseCaseImpl implements SyncEventMembersUseCase {
    
    private final MeetupPort meetupPort;
    
    @Override
    public int execute(Long eventId) {
        return meetupPort.syncEventMembers(eventId);
    }
    
    @Override
    public int executeByMeetupId(String meetupId) {
        return meetupPort.syncEventMembersByMeetupId(meetupId);
    }
}