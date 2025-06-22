package com.dominikdorn.javavienna.portal.usecase.participant;

public interface SyncEventMembersUseCase {
    
    int execute(Long eventId);
    
    int executeByMeetupId(String meetupId);
}