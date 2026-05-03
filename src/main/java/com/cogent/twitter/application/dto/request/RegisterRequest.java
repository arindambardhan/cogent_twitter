package com.cogent.twitter.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record RegisterRequest(

        @NotBlank(message = "Display name is required")
        @Size(max = 50, message = "Display name must be at most 50 characters")
        String displayName,

        // email OR phone must be provided; cross-field rule: see isContactProvided() below
        String email,

        String phone,

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password,

        @Size(max = 160, message = "Bio must be at most 160 characters")
        String bio

) {
    /**
     * Cross-field rule: at least one contact method must be present.
     * Jakarta Validation evaluates @AssertTrue methods named is*() on the record instance,
     * so this fires before the request ever reaches the service.
     */
    @jakarta.validation.constraints.AssertTrue(message = "Email or phone number is required")
    public boolean isContactProvided() {
        return (email != null && !email.isBlank()) || (phone != null && !phone.isBlank());
    }
}