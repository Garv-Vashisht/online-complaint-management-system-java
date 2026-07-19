package com.complaintapp.model;

import java.time.Instant;

/** A single follow-up comment on a complaint (from either the submitter or an admin). */
public class Comment {
    private final long id;
    private final long complaintId;
    private final long authorId;
    private final String text;
    private final Instant createdAt;

    public Comment(long id, long complaintId, long authorId, String text) {
        this.id = id;
        this.complaintId = complaintId;
        this.authorId = authorId;
        this.text = text;
        this.createdAt = Instant.now();
    }

    public long getId() {
        return id;
    }

    public long getComplaintId() {
        return complaintId;
    }

    public long getAuthorId() {
        return authorId;
    }

    public String getText() {
        return text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
