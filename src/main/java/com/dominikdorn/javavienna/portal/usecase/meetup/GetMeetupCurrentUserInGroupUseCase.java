package com.dominikdorn.javavienna.portal.usecase.meetup;

/**
 * Use case for getting current user information in group context
 */
public interface GetMeetupCurrentUserInGroupUseCase {
    
    /**
     * Get current user information in group context
     * @return User in group information as a string
     */
    String execute();
}