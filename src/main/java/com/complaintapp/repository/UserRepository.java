package com.complaintapp.repository;

import com.complaintapp.model.Role;
import com.complaintapp.model.User;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory user storage. A real deployment would swap this for a JPA
 * repository backed by a database — see docs/architecture.md's Future
 * Improvements — but the service layer above it wouldn't need to change,
 * since it only depends on this repository's method signatures.
 */
@Repository
public class UserRepository {

    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(100);

    public User save(String name, String email, String password, Role role) {
        long id = idSeq.incrementAndGet();
        User user = new User(id, name, email, password, role);
        users.put(id, user);
        return user;
    }

    public Optional<User> findById(long id) {
        return Optional.ofNullable(users.get(id));
    }

    public Optional<User> findByEmail(String email) {
        return users.values().stream()
                .filter(u -> u.email().equalsIgnoreCase(email))
                .findFirst();
    }

    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }
}
