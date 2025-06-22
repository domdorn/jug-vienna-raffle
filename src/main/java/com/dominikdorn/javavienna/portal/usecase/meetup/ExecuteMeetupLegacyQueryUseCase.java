package com.dominikdorn.javavienna.portal.usecase.meetup;

/**
 * Use case for executing legacy queries against Meetup API
 */
public interface ExecuteMeetupLegacyQueryUseCase {
    
    /**
     * Execute a legacy query against Meetup API
     * @param query The query string
     * @return Query result as a string
     */
    String execute(String query);
}