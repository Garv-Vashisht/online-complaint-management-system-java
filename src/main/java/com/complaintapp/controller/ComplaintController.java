package com.complaintapp.controller;

import com.complaintapp.dto.Requests.AssignRequest;
import com.complaintapp.dto.Requests.CommentRequest;
import com.complaintapp.dto.Requests.CreateComplaintRequest;
import com.complaintapp.dto.Requests.StatusRequest;
import com.complaintapp.dto.Responses.ComplaintResponse;
import com.complaintapp.model.Complaint;
import com.complaintapp.model.Session;
import com.complaintapp.service.AuthService;
import com.complaintapp.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * All complaint-related endpoints. Every method resolves the caller's
 * Session from the X-Auth header first (via AuthService), then delegates
 * every business rule to ComplaintService — this controller only handles
 * HTTP concerns (headers, path/query params, status codes).
 */
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final AuthService authService;

    public ComplaintController(ComplaintService complaintService, AuthService authService) {
        this.complaintService = complaintService;
        this.authService = authService;
    }

    @GetMapping("/mine")
    public List<ComplaintResponse> myComplaints(@RequestHeader("X-Auth") String token) {
        Session session = authService.requireSession(token);
        return complaintService.myComplaints(session).stream()
                .map(complaintService::toResponse)
                .toList();
    }

    @PostMapping
    public ComplaintResponse create(@RequestHeader("X-Auth") String token,
                                     @Valid @RequestBody CreateComplaintRequest req) {
        Session session = authService.requireSession(token);
        Complaint complaint = complaintService.create(session, req);
        return complaintService.toResponse(complaint);
    }

    @GetMapping("/{id}")
    public ComplaintResponse getById(@RequestHeader("X-Auth") String token, @PathVariable long id) {
        Session session = authService.requireSession(token);
        Complaint complaint = complaintService.view(session, id);
        return complaintService.toResponse(complaint);
    }

    @PostMapping("/{id}/comments")
    public ComplaintResponse addComment(@RequestHeader("X-Auth") String token,
                                         @PathVariable long id,
                                         @Valid @RequestBody CommentRequest req) {
        Session session = authService.requireSession(token);
        Complaint complaint = complaintService.addComment(session, id, req.text());
        return complaintService.toResponse(complaint);
    }

    @PatchMapping("/{id}/assign")
    public ComplaintResponse assign(@RequestHeader("X-Auth") String token,
                                     @PathVariable long id,
                                     @Valid @RequestBody AssignRequest req) {
        Session session = authService.requireSession(token);
        Complaint complaint = complaintService.assign(session, id, req.assigneeId());
        return complaintService.toResponse(complaint);
    }

    @PatchMapping("/{id}/status")
    public ComplaintResponse changeStatus(@RequestHeader("X-Auth") String token,
                                           @PathVariable long id,
                                           @Valid @RequestBody StatusRequest req) {
        Session session = authService.requireSession(token);
        Complaint complaint = complaintService.changeStatus(session, id, req.status());
        return complaintService.toResponse(complaint);
    }

    @GetMapping("/search")
    public List<ComplaintResponse> search(@RequestHeader("X-Auth") String token,
                                           @RequestParam(required = false) String status,
                                           @RequestParam(required = false) String category,
                                           @RequestParam(required = false) String q) {
        Session session = authService.requireSession(token);
        return complaintService.search(session, status, category, q).stream()
                .map(complaintService::toResponse)
                .toList();
    }
}
