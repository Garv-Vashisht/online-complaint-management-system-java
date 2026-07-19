package com.complaintapp.model;

/**
 * Lifecycle state of a complaint. See docs/architecture.md for the full
 * state machine and exactly which role can trigger which transition.
 */
public enum ComplaintStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED
}
