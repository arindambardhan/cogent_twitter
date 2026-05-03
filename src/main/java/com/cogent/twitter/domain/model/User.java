package com.cogent.twitter.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Core user aggregate.  Stored in users.xlsx.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private String        id;           // UUID
    private String        username;     // unique handle (e.g. @john)
    private String        email;        // optional if phone provided
    private String        phone;        // optional if email provided
    private String        displayName;  // shown in UI
    private String        passwordHash; // BCrypt hash — never store plaintext
    private Role          role;
    private LocalDate     dateOfBirth;
    private String        bio;
    private LocalDateTime createdAt;
    private boolean       active;
}