package com.complaintapp.service;

import com.complaintapp.dto.Requests.RegisterRequest;
import com.complaintapp.exception.ConflictException;
import com.complaintapp.model.Role;
import com.complaintapp.model.User;
import com.complaintapp.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Seeds a demo admin and a demo user on startup so the API is immediately testable — see README's "Sample Login Credentials". */
    @PostConstruct
    public void seedDemoUsers() {
        userRepository.save("Admin", "admin@example.com", "admin123", Role.ADMIN);
        userRepository.save("Student", "user@example.com", "user1234", Role.USER);
    }

    public User register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new ConflictException("Email already registered");
        }
        return userRepository.save(req.name(), req.email(), req.password(), Role.USER);
    }
}
