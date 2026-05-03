package com.cogent.twitter.presentation.controller;

import com.cogent.twitter.application.dto.request.LoginRequest;
import com.cogent.twitter.application.dto.request.RegisterRequest;
import com.cogent.twitter.application.dto.response.AuthResponse;
import com.cogent.twitter.application.dto.response.ResponseCode;
import com.cogent.twitter.application.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * POST /api/auth/register  — create account
 * POST /api/auth/login     — authenticate, receive JWT
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseCode register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
