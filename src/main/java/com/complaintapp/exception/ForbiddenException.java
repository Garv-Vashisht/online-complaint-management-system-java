package com.complaintapp.exception;

/** Thrown when the caller is authenticated but not allowed to perform this action (maps to HTTP 403). */
public class ForbiddenException extends ApiException {
    public ForbiddenException(String message) {
        super(message);
    }
}
