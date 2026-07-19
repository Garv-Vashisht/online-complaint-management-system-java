package com.complaintapp.repository;

import com.complaintapp.model.Session;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory session storage. Sessions are lost on restart — matches the reference implementation's demo scope. */
@Repository
public class SessionRepository {

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public void save(Session session) {
        sessions.put(session.token(), session);
    }

    public Optional<Session> findByToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(sessions.get(token));
    }
}
