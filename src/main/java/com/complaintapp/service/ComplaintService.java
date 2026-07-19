package com.complaintapp.service;

import com.complaintapp.dto.Requests.CreateComplaintRequest;
import com.complaintapp.dto.Responses.CommentResponse;
import com.complaintapp.dto.Responses.ComplaintResponse;
import com.complaintapp.exception.ForbiddenException;
import com.complaintapp.exception.InvalidRequestException;
import com.complaintapp.exception.NotFoundException;
import com.complaintapp.model.Comment;
import com.complaintapp.model.Complaint;
import com.complaintapp.model.ComplaintStatus;
import com.complaintapp.model.Role;
import com.complaintapp.model.Session;
import com.complaintapp.model.User;
import com.complaintapp.repository.CommentRepository;
import com.complaintapp.repository.ComplaintRepository;
import com.complaintapp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * All complaint business rules live here: creation, commenting,
 * assignment, and status-transition rules. Deliberately framework-light
 * (only depends on the repositories and exceptions, not on any web/HTTP
 * types) so it stays testable independent of Spring MVC.
 */
@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public ComplaintService(ComplaintRepository complaintRepository,
                             CommentRepository commentRepository,
                             UserRepository userRepository) {
        this.complaintRepository = complaintRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    public Complaint create(Session session, CreateComplaintRequest req) {
        return complaintRepository.save(session.userId(), req.title(), req.description(), req.category(), req.priority());
    }

    public List<Complaint> myComplaints(Session session) {
        return complaintRepository.findByUserId(session.userId());
    }

    public Complaint getByIdOrThrow(long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Complaint not found: " + id));
    }

    /** Any authenticated user may view any complaint by ID (matches the reference implementation's scope — see docs/architecture.md for the access-control trade-off this implies). */
    public Complaint view(Session session, long id) {
        return getByIdOrThrow(id);
    }

    public Complaint addComment(Session session, long complaintId, String text) {
        Complaint complaint = getByIdOrThrow(complaintId);
        commentRepository.save(complaintId, session.userId(), text);
        complaint.touch();
        return complaint;
    }

    /** Admin-only: assigns an admin to handle the complaint and moves it to IN_PROGRESS. */
    public Complaint assign(Session session, long complaintId, long assigneeId) {
        requireAdmin(session);
        Complaint complaint = getByIdOrThrow(complaintId);

        User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new InvalidRequestException("Assignee must be an existing admin"));
        if (assignee.role() != Role.ADMIN) {
            throw new InvalidRequestException("Assignee must be an admin");
        }

        complaint.setAssigneeId(assignee.id());
        complaint.setStatus(ComplaintStatus.IN_PROGRESS);
        return complaint;
    }

    /**
     * Status-change rules:
     *  - Admins may move a complaint to IN_PROGRESS, RESOLVED, or CLOSED, but never back to OPEN.
     *  - A regular user may only close their OWN complaint, and only once it's RESOLVED.
     */
    public Complaint changeStatus(Session session, long complaintId, ComplaintStatus newStatus) {
        Complaint complaint = getByIdOrThrow(complaintId);

        if (session.role() == Role.ADMIN) {
            if (newStatus == ComplaintStatus.OPEN) {
                throw new InvalidRequestException("Cannot move a complaint back to OPEN");
            }
            complaint.setStatus(newStatus);
        } else {
            if (complaint.getUserId() != session.userId()) {
                throw new ForbiddenException("Not your complaint");
            }
            if (newStatus != ComplaintStatus.CLOSED || complaint.getStatus() != ComplaintStatus.RESOLVED) {
                throw new InvalidRequestException("You may only close a complaint that is currently RESOLVED");
            }
            complaint.setStatus(ComplaintStatus.CLOSED);
        }
        return complaint;
    }

    /** Admin-only: search/filter across all complaints. */
    public List<Complaint> search(Session session, String status, String category, String query) {
        requireAdmin(session);
        return complaintRepository.findAll().stream()
                .filter(c -> status == null || c.getStatus().name().equalsIgnoreCase(status))
                .filter(c -> category == null || c.getCategory().name().equalsIgnoreCase(category))
                .filter(c -> query == null
                        || c.getTitle().toLowerCase().contains(query.toLowerCase())
                        || c.getDescription().toLowerCase().contains(query.toLowerCase()))
                .toList();
    }

    private void requireAdmin(Session session) {
        if (session.role() != Role.ADMIN) {
            throw new ForbiddenException("Admin only");
        }
    }

    /** Maps the internal Complaint model (+ its comments) to the JSON response shape. */
    public ComplaintResponse toResponse(Complaint c) {
        List<CommentResponse> comments = commentRepository.findByComplaintId(c.getId()).stream()
                .map(this::toCommentResponse)
                .toList();
        return new ComplaintResponse(
                c.getId(), c.getUserId(), c.getTitle(), c.getDescription(),
                c.getCategory(), c.getPriority(), c.getStatus(),
                c.getCreatedAt(), c.getUpdatedAt(), c.getAssigneeId(), c.getResolutionNote(),
                comments
        );
    }

    private CommentResponse toCommentResponse(Comment comment) {
        String authorName = userRepository.findById(comment.getAuthorId())
                .map(User::name)
                .orElse("Unknown");
        return new CommentResponse(comment.getId(), comment.getAuthorId(), authorName, comment.getText(), comment.getCreatedAt());
    }
}
