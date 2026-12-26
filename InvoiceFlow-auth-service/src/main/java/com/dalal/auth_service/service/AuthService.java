
package com.dalal.auth_service.service;

import com.dalal.auth_service.dto.AuthResponse;
import com.dalal.auth_service.dto.LoginRequest;
import com.dalal.auth_service.dto.MeResponse;
import com.dalal.auth_service.dto.RegisterRequest;
import com.dalal.auth_service.entity.User;
import com.dalal.auth_service.repository.UserRepository;
import com.dalal.auth_service.security.JwtService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
        UserRepository users,
        PasswordEncoder passwordEncoder,
        JwtService jwtService
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // REGISTER
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.email());

        // Check whether the email already exists.
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "An account with this email already exists."
            );
        }

        try {
            // Hash the password before storing it.
            String encodedPassword =
                passwordEncoder.encode(request.password());

            // Create a new user. The constructor assigns Role.USER.
            User user = new User(
                request.name().trim(),
                email,
                encodedPassword
            );

            // Save the user to PostgreSQL.
            User savedUser = users.saveAndFlush(user);

            // Generate JWT and return the response.
            return createResponse(savedUser);

        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "An account with this email already exists."
            );
        }
    }

    // LOGIN
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email = normalizeEmail(request.email());

        User user = users.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password."
            ));

        // Compare the submitted password with the stored BCrypt hash.
        if (!passwordEncoder.matches(
            request.password(),
            user.getPasswordHash()
        )) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password."
            );
        }

        return createResponse(user);
    }

    // GET CURRENT USER
    @Transactional(readOnly = true)
    public MeResponse getCurrentUser(UUID userId) {

        User user = users.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found."
            ));

        return new MeResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole().name()
        );
    }

    // CREATE AUTHENTICATION RESPONSE
    private AuthResponse createResponse(User user) {

        String token = jwtService.generateToken(user);

        return new AuthResponse(
            token,
            "Bearer",
            jwtService.getExpirationSeconds(),
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole().name()
        );
    }

    // NORMALIZE EMAIL
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
