package com.complaintapp.model;

import java.time.Instant;

/**
 * A single complaint ticket. Mutable by design (status, assignee, and
 * updatedAt change over its lifecycle) but its identity fields (id,
 * userId, createdAt) never change after creation.
 */
public class Complaint {
    private final long id;
    private final long userId;
    private final String title;
    private final String description;
    private final ComplaintCategory category;
    private final ComplaintPriority priority;
    private ComplaintStatus status;
    private final Instant createdAt;
    private Instant updatedAt;
    private Long assigneeId; // user id of the admin handling this complaint, if any
    private String resolutionNote;

    public Complaint(long id, long userId, String title, String description,
                      ComplaintCategory category, ComplaintPriority priority) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = ComplaintStatus.OPEN;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ComplaintCategory getCategory() {
        return category;
    }

    public ComplaintPriority getPriority() {
        return priority;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
        touch();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
        touch();
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = resolutionNote;
        touch();
    }

    /** Marks this complaint as modified "now" — called by every setter above. */
    public void touch() {
        this.updatedAt = Instant.now();
    }
}
