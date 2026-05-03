package com.cogent.twitter.application.dto.response;

import com.cogent.twitter.domain.model.Role;

/**
 * Returned after a successful login or registration.
 */
public record AuthResponse(
        String token,
        String username,
        String displayName,
        Role   role,
        String message
) {}