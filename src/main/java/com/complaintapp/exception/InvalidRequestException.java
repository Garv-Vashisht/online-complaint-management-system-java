package com.complaintapp.exception;

/**
 * Thrown for business-rule validation failures that go beyond simple
 * field-level checks (which are instead handled by Jakarta Bean
 * Validation annotations on the request DTOs) — e.g. an invalid status
 * transition (maps to HTTP 400).
 */
public class InvalidRequestException extends ApiException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
