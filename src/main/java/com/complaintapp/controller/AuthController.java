package com.complaintapp.controller;

import com.complaintapp.dto.Requests.LoginRequest;
import com.complaintapp.dto.Responses.LoginResponse;
import com.complaintapp.model.Session;
import com.complaintapp.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        Session session = authService.login(req);
        return ResponseEntity.ok(new LoginResponse(session.token(), session.userId(), session.role()));
    }
}
