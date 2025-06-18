package com.dominikdorn.javavienna.portal.common.exception;

/**
 * Exception thrown when Meetup API operations fail
 */
public class MeetupApiException extends Exception {
    public MeetupApiException(String message) {
        super(message);
    }
    
    public MeetupApiException(String message, Throwable cause) {
        super(message, cause);
    }
}