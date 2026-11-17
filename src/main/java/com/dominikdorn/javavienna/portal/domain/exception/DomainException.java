package com.dominikdorn.javavienna.portal.domain.exception;

import java.util.HashMap;
import java.util.Map;

/**
 * Base exception class for all domain-specific exceptions. Provides error codes and contextual
 * information for better error handling.
 */
public class DomainException extends RuntimeException {
  private final ErrorCode errorCode;
  private final Map<String, Object> context;

  public DomainException(ErrorCode errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
    this.context = new HashMap<>();
  }

  public DomainException(ErrorCode errorCode, String message, Throwable cause) {
    super(message, cause);
    this.errorCode = errorCode;
    this.context = new HashMap<>();
  }

  /**
   * Adds contextual information to the exception. This can be used for debugging or detailed error
   * reporting.
   *
   * @param key The context key
   * @param value The context value
   * @return This exception for fluent API
   */
  public DomainException addContext(String key, Object value) {
    context.put(key, value);
    return this;
  }

  public ErrorCode getErrorCode() {
    return errorCode;
  }

  public Map<String, Object> getContext() {
    return context;
  }

  /**
   * Gets the error details as a map including code, message, and context.
   *
   * @return Map containing all error information
   */
  public Map<String, Object> getErrorDetails() {
    Map<String, Object> details = new HashMap<>();
    details.put("code", errorCode.getCode());
    details.put("message", getMessage());
    details.put("context", context);
    return details;
  }
}
