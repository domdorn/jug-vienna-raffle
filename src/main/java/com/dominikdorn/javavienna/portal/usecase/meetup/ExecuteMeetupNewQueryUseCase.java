package com.dominikdorn.javavienna.portal.usecase.meetup;

/**
 * Use case for executing new queries against Meetup API
 */
public interface ExecuteMeetupNewQueryUseCase {
    
    /**
     * Execute a new query against Meetup API
     * @param query The query string
     * @return Query result as a string
     */
    String execute(String query);
}