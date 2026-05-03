package com.cogent.twitter.application.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Login payload.
 * {@code identifier} accepts either a username or an email address,
 * matching the X (Twitter) sign-in experience.
 */
public record LoginRequest(

        @NotBlank(message = "Username or email is required")
        String identifier,

        @NotBlank(message = "Password is required")
        String password

) {}