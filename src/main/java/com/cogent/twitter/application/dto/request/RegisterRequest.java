package com.cogent.twitter.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * Registration payload — mirrors the X (Twitter) sign-up flow:
 *   1. Display name
 *   2. Email OR phone (at least one required — validated in AuthService)
 *   3. Date of birth
 *   4. Username (the handle)
 *   5. Password
 *   6. Optional bio
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "Display name is required")
    @Size(max = 50, message = "Display name must be at most 50 characters")
    private String displayName;

    // Either email or phone must be provided; business logic validates this.
    private String email;

    private String phone;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @Size(max = 160, message = "Bio must be at most 160 characters")
    private String bio;
}