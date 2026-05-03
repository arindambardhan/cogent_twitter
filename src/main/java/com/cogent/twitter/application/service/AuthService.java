package com.cogent.twitter.application.service;

import com.cogent.twitter.application.dto.request.LoginRequest;
import com.cogent.twitter.application.dto.request.RegisterRequest;
import com.cogent.twitter.application.dto.response.AuthResponse;
import com.cogent.twitter.domain.factory.UserFactory;
import com.cogent.twitter.domain.model.User;
import com.cogent.twitter.domain.repository.UserRepository;
import com.cogent.twitter.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Handles registration and login.
 *
 * Facade Pattern — one entry point hiding the complexity of
 * password hashing, uniqueness checks, JWT generation, and Excel persistence.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil         jwtUtil;

    // -------------------------------------------------------------------------
    // Registration — mirrors the X (Twitter) sign-up flow
    // -------------------------------------------------------------------------

    /**
     * Steps (mimicking X):
     *   1. Validate that email or phone is provided
     *   2. Check username uniqueness
     *   3. Check email uniqueness (if supplied)
     *   4. Hash password (BCrypt)
     *   5. Persist via UserFactory → UserRepository
     *   6. Issue JWT
     */
    public AuthResponse register(RegisterRequest request) {
        requireEmailOrPhone(request);
        assertUsernameNotTaken(request.getUsername());

        if (StringUtils.hasText(request.getEmail())) {
            assertEmailNotTaken(request.getEmail());
        }

        String passwordHash = passwordEncoder.encode(request.getPassword());

        User user = UserFactory.createRegularUser(
                request.getUsername().toLowerCase().trim(),
                request.getEmail(),
                request.getPhone(),
                request.getDisplayName(),
                passwordHash,
                request.getDateOfBirth(),
                request.getBio()
        );

        userRepository.save(user);

        return AuthResponse.builder()
                .token(jwtUtil.generateToken(user))
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .role(user.getRole())
                .message("Welcome to Cogent Twitter, @" + user.getUsername() + "!")
                .build();
    }

    // -------------------------------------------------------------------------
    // Login
    // -------------------------------------------------------------------------

    /**
     * The {@code identifier} field accepts either a username or an email.
     */
    public AuthResponse login(LoginRequest request) {
        User user = resolveUser(request.getIdentifier());

        if (!user.isActive()) {
            throw new IllegalStateException("Your account has been deactivated. Contact support.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials.");
        }

        return AuthResponse.builder()
                .token(jwtUtil.generateToken(user))
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .role(user.getRole())
                .message("Login successful.")
                .build();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void requireEmailOrPhone(RegisterRequest request) {
        boolean hasEmail = StringUtils.hasText(request.getEmail());
        boolean hasPhone = StringUtils.hasText(request.getPhone());
        if (!hasEmail && !hasPhone) {
            throw new IllegalArgumentException("Email or phone number is required.");
        }
    }

    private void assertUsernameNotTaken(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalStateException("Username @" + username + " is already taken.");
        }
    }

    private void assertEmailNotTaken(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException("An account with this email already exists.");
        }
    }

    /**
     * Tries to find a user by username first, then falls back to email.
     */
    private User resolveUser(String identifier) {
        return userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + identifier));
    }
}