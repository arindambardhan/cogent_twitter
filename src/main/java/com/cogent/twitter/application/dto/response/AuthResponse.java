package com.cogent.twitter.application.dto.response;

import com.cogent.twitter.domain.model.Role;
import lombok.Builder;
import lombok.Data;

/**
 * Returned after a successful login or registration.
 */
@Data
@Builder
public class AuthResponse {
    private String token;
    private String username;
    private String displayName;
    private Role   role;
    private String message;
}