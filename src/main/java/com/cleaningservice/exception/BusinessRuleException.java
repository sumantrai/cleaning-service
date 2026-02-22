package com.cleaningservice.exception;

/**
 * Thrown when a business rule is violated (wrong hours, Friday, bad duration, etc.).
 * Maps to HTTP 422 Unprocessable Entity.
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
