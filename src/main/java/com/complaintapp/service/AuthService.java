package com.complaintapp.service;

import com.complaintapp.dto.Requests.LoginRequest;
import com.complaintapp.exception.UnauthorizedException;
import com.complaintapp.model.Session;
import com.complaintapp.model.User;
import com.complaintapp.repository.SessionRepository;
import com.complaintapp.repository.UserRepository;
import com.complaintapp.utility.TokenGenerator;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Handles the demo token-based auth scheme: login returns an opaque
 * token, and every subsequent request resolves that token back to a
 * Session via the X-Auth header. See docs/architecture.md's Security
 * Notes for why this is intentionally simple and what a production
 * version would use instead (e.g. Spring Security + JWT).
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final TokenGenerator tokenGenerator;

    public AuthService(UserRepository userRepository, SessionRepository sessionRepository, TokenGenerator tokenGenerator) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.tokenGenerator = tokenGenerator;
    }

    public Session login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .filter(u -> u.password().equals(req.password()))
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        String token = tokenGenerator.newToken();
        Session session = new Session(token, user.id(), user.role(), Instant.now());
        sessionRepository.save(session);
        return session;
    }

    /** Resolves the X-Auth header value to an active Session, or throws 401 if missing/invalid. */
    public Session requireSession(String token) {
        return sessionRepository.findByToken(token)
                .orElseThrow(() -> new UnauthorizedException("Missing or invalid X-Auth token"));
    }
}
