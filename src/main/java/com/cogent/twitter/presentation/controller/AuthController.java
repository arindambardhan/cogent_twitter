package com.cogent.twitter.presentation.controller;

import com.cogent.twitter.application.dto.request.LoginRequest;
import com.cogent.twitter.application.dto.request.RegisterRequest;
import com.cogent.twitter.application.dto.response.ApiResponse;
import com.cogent.twitter.application.dto.response.AuthResponse;
import com.cogent.twitter.application.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public endpoints — no authentication required.
 *
 * POST /api/auth/register   → create account (mirrors X sign-up)
 * POST /api/auth/login      → authenticate and receive JWT
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Register a new user account.
     *
     * Request body:
     * {
     *   "displayName":  "Jane Doe",
     *   "email":        "jane@example.com",   // email OR phone required
     *   "phone":        "+91-9999999999",
     *   "dateOfBirth":  "1995-06-15",
     *   "username":     "jane_doe",
     *   "password":     "Secure@123",
     *   "bio":          "Just vibing."         // optional
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account created successfully.", response));
    }

    /**
     * Login with username or email + password.
     *
     * Request body:
     * {
     *   "identifier": "jane_doe",   // username OR email
     *   "password":   "Secure@123"
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}