package com.cogent.twitter.application.dto.response;

import com.cogent.twitter.domain.model.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Public user profile — password hash never included.
 */
@Data
@Builder
public class UserResponse {
    private String        id;
    private String        username;
    private String        displayName;
    private String        bio;
    private Role          role;
    private LocalDateTime createdAt;
    private int           followersCount;
    private int           followingCount;
}