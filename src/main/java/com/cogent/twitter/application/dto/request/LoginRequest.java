package com.cogent.twitter.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Login payload.
 * The {@code identifier} field accepts either a username or an email address,
 * matching the X (Twitter) sign-in experience.
 */
@Data
public class LoginRequest {

    @NotBlank(message = "Username or email is required")
    private String identifier; // username or email

    @NotBlank(message = "Password is required")
    private String password;
}