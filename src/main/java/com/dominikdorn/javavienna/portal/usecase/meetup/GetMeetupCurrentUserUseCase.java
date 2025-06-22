package com.dominikdorn.javavienna.portal.usecase.meetup;

/**
 * Use case for getting current user information from Meetup API
 */
public interface GetMeetupCurrentUserUseCase {
    
    /**
     * Get current user information from Meetup API
     * @return User information as a string
     */
    String execute();
}