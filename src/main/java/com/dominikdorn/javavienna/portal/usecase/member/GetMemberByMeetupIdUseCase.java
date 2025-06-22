package com.dominikdorn.javavienna.portal.usecase.member;

import com.dominikdorn.javavienna.portal.domain.model.MemberFormRecord;

import java.util.Optional;

/**
 * Use case for retrieving a member by their Meetup ID
 */
public interface GetMemberByMeetupIdUseCase {
    
    /**
     * Get a member form by Meetup ID
     * @param meetupId The Meetup ID
     * @return The member form if found, empty otherwise
     */
    Optional<MemberFormRecord> execute(String meetupId);
}