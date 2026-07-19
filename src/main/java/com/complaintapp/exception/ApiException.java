package com.complaintapp.exception;

/** Base type for all application-level errors that should map to a specific HTTP status. */
public abstract class ApiException extends RuntimeException {
    protected ApiException(String message) {
        super(message);
    }
}
