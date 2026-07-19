package com.complaintapp.exception;

/** Thrown when a request has no valid session token (maps to HTTP 401). */
public class UnauthorizedException extends ApiException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
