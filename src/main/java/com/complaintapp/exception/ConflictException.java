package com.complaintapp.exception;

/** Thrown for state conflicts, e.g. registering an email that's already taken (maps to HTTP 409). */
public class ConflictException extends ApiException {
    public ConflictException(String message) {
        super(message);
    }
}
