package com.dominikdorn.javavienna.portal.domain.exception;

/**
 * Exception thrown when a requested resource cannot be found.
 */
public class NotFoundException extends DomainException {
    
    public NotFoundException(String resourceType, Object identifier) {
        super(ErrorCode.NOT_FOUND, String.format("%s not found with identifier: %s", resourceType, identifier));
        addContext("resourceType", resourceType);
        addContext("identifier", identifier);
    }
    
    public NotFoundException(String message) {
        super(ErrorCode.NOT_FOUND, message);
    }
}