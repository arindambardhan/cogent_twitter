package com.cogent.twitter.application.service;

import com.cogent.twitter.application.dto.request.LoginRequest;
import com.cogent.twitter.application.dto.request.RegisterRequest;
import com.cogent.twitter.application.dto.response.AuthResponse;
import com.cogent.twitter.application.dto.response.ResponseCode;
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
 * Field-level validation (blank checks, size limits, email-or-phone rule) is
 * enforced by Jakarta constraints on the request Records — this service only
 * handles business-rule validation (uniqueness against the store).
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ResponseCode register(RegisterRequest request) {
        assertUsernameNotTaken(request.username());

        if (StringUtils.hasText(request.email())) {
            assertEmailNotTaken(request.email());
        }

        String passwordHash = passwordEncoder.encode(request.password());

        User user = UserFactory.createRegularUser(
                request.username().toLowerCase().trim(),
                request.email(),
                request.phone(),
                request.displayName(),
                passwordHash,
                request.dateOfBirth(),
                request.bio()
        );

        userRepository.save(user);
        return ResponseCode.of("USER_REGISTERED");
    }

    public AuthResponse login(LoginRequest request) {
        User user = resolveUser(request.identifier());

        if (!user.isActive()) {
            throw new IllegalStateException("Your account has been deactivated. Contact support.");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials.");
        }

        return new AuthResponse(
                jwtUtil.generateToken(user),
                user.getUsername(),
                user.getDisplayName(),
                user.getRole(),
                "LOGIN_SUCCESSFUL"
        );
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

    private User resolveUser(String identifier) {
        return userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + identifier));
    }
}
