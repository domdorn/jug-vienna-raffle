package com.dominikdorn.javavienna.portal.domain.exception;

/**
 * Exception thrown when attempting to create a duplicate entry.
 */
public class DuplicateEntryException extends DomainException {
    
    public DuplicateEntryException(String message) {
        super(ErrorCode.DUPLICATE_ENTRY, message);
    }
    
    public DuplicateEntryException(String resourceType, String field, Object value) {
        super(ErrorCode.DUPLICATE_ENTRY, 
              String.format("%s with %s '%s' already exists", resourceType, field, value));
        addContext("resourceType", resourceType);
        addContext("field", field);
        addContext("value", value);
    }
}