package com.dominikdorn.javavienna.portal.domain.exception;

/**
 * Enumeration of all error codes used in the domain layer. Provides consistent error identification
 * across the application.
 */
public enum ErrorCode {
  // Validation errors (1000-1999)
  VALIDATION_ERROR("ERR-1000", "Validation failed"),
  INVALID_INPUT("ERR-1001", "Invalid input provided"),
  MISSING_REQUIRED_FIELD("ERR-1002", "Required field is missing"),
  INVALID_FORMAT("ERR-1003", "Invalid format"),

  // Resource errors (2000-2999)
  NOT_FOUND("ERR-2000", "Resource not found"),
  ALREADY_EXISTS("ERR-2001", "Resource already exists"),
  DUPLICATE_ENTRY("ERR-2002", "Duplicate entry"),

  // Business rule errors (3000-3999)
  BUSINESS_RULE_VIOLATION("ERR-3000", "Business rule violated"),
  INSUFFICIENT_PERMISSIONS("ERR-3001", "Insufficient permissions"),
  OPERATION_NOT_ALLOWED("ERR-3002", "Operation not allowed"),
  INVALID_STATE("ERR-3003", "Invalid state for operation"),

  // External service errors (4000-4999)
  EXTERNAL_SERVICE_ERROR("ERR-4000", "External service error"),
  TIMEOUT_ERROR("ERR-4001", "Operation timed out"),

  // System errors (5000-5999)
  INTERNAL_ERROR("ERR-5000", "Internal system error"),
  DATABASE_ERROR("ERR-5001", "Database operation failed"),
  CONFIGURATION_ERROR("ERR-5002", "Configuration error");

  private final String code;
  private final String defaultMessage;

  ErrorCode(String code, String defaultMessage) {
    this.code = code;
    this.defaultMessage = defaultMessage;
  }

  public String getCode() {
    return code;
  }

  public String getDefaultMessage() {
    return defaultMessage;
  }
}
