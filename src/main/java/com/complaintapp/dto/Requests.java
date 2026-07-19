package com.complaintapp.dto;

import com.complaintapp.model.ComplaintCategory;
import com.complaintapp.model.ComplaintPriority;
import com.complaintapp.model.ComplaintStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTOs — one record per incoming JSON body, each carrying its own
 * Bean Validation constraints. Spring validates these automatically when
 * a controller method parameter is annotated with @Valid, and any
 * violation is turned into a clean 400 response by GlobalExceptionHandler.
 */
public final class Requests {

    private Requests() {
    }

    public record RegisterRequest(
            @NotBlank(message = "must not be blank") String name,
            @Email(message = "must be a valid email") String email,
            @Size(min = 4, message = "must be at least 4 characters") String password
    ) {
    }

    public record LoginRequest(
            @Email(message = "must be a valid email") String email,
            @NotBlank(message = "must not be blank") String password
    ) {
    }

    public record CreateComplaintRequest(
            @Size(min = 3, message = "must be at least 3 characters") String title,
            @Size(min = 10, message = "must be at least 10 characters") String description,
            @NotNull(message = "must be provided") ComplaintCategory category,
            @NotNull(message = "must be provided") ComplaintPriority priority
    ) {
    }

    public record CommentRequest(
            @Size(min = 2, message = "must be at least 2 characters") String text
    ) {
    }

    public record AssignRequest(
            @NotNull(message = "must be provided") Long assigneeId
    ) {
    }

    public record StatusRequest(
            @NotNull(message = "must be provided") ComplaintStatus status
    ) {
    }
}
