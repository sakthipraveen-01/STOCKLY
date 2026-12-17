package com.stockly.backend.service;

import com.stockly.backend.dto.AuthResponse;
import com.stockly.backend.dto.LoginRequest;
import com.stockly.backend.dto.RegisterRequest;
import com.stockly.backend.model.User;
import com.stockly.backend.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request == null || isBlank(request.fullName()) || isBlank(request.email()) || isBlank(request.password())) {
            throw new IllegalArgumentException("Full name, email, and password are required");
        }
        if (request.password().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Email already registered: " + normalizedEmail);
        }

        User user = new User(
                request.fullName().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                "ADMIN"
        );
        User saved = userRepository.save(user);
        return new AuthResponse(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getRole(), "Registration successful");
    }

    public AuthResponse login(LoginRequest request) {
        if (request == null || isBlank(request.email()) || isBlank(request.password())) {
            throw new IllegalArgumentException("Email and password are required");
        }
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return new AuthResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole(), "Login successful");
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
