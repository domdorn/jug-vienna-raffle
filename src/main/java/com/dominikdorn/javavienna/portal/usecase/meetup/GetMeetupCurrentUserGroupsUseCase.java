package com.dominikdorn.javavienna.portal.usecase.meetup;

/**
 * Use case for getting groups for current user
 */
public interface GetMeetupCurrentUserGroupsUseCase {
    
    /**
     * Get groups for current user
     * @return Groups information as a string
     */
    String execute();
}