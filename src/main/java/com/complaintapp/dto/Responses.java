package com.complaintapp.dto;

import com.complaintapp.model.ComplaintCategory;
import com.complaintapp.model.ComplaintPriority;
import com.complaintapp.model.ComplaintStatus;
import com.complaintapp.model.Role;

import java.time.Instant;
import java.util.List;

/** Response DTOs — shape the JSON actually returned to clients, decoupled from the internal model classes. */
public final class Responses {

    private Responses() {
    }

    public record UserSummary(long id, String email) {
    }

    public record LoginResponse(String token, long userId, Role role) {
    }

    public record CommentResponse(long id, long authorId, String authorName, String text, Instant createdAt) {
    }

    public record ComplaintResponse(
            long id, long userId, String title, String description,
            ComplaintCategory category, ComplaintPriority priority, ComplaintStatus status,
            Instant createdAt, Instant updatedAt, Long assigneeId, String resolutionNote,
            List<CommentResponse> comments
    ) {
    }

    public record ErrorResponse(String error, int status, String timestamp) {
    }
}
