package com.complaintapp.model;

import java.time.Instant;

/**
 * An active login session: maps an opaque token to the user who owns it.
 * Held in memory only (see repository.SessionRepository) — restarting the
 * app invalidates all sessions, same as the reference implementation.
 */
public record Session(String token, long userId, Role role, Instant createdAt) {
}
