package com.complaintapp.model;

/**
 * A registered user (either USER or ADMIN role). Immutable — role changes
 * or password resets would replace the stored record rather than mutate it
 * in this simple in-memory design.
 *
 * NOTE: the password field is plaintext for demo simplicity, matching the
 * scope of this student project. See docs/architecture.md's Security
 * Notes for why this would need to change (e.g. BCrypt hashing) before any
 * real-world use.
 */
public record User(long id, String name, String email, String password, Role role) {
}
