package com.complaintapp.exception;

/** Thrown when a referenced user or complaint doesn't exist (maps to HTTP 404). */
public class NotFoundException extends ApiException {
    public NotFoundException(String message) {
        super(message);
    }
}
