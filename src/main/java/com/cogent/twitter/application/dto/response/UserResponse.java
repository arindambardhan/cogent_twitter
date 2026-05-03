package com.cogent.twitter.application.dto.response;

import com.cogent.twitter.domain.model.Role;

import java.time.LocalDateTime;

public record UserResponse(
        String username,
        String displayName,
        String bio,
        Role role,
        LocalDateTime createdAt,
        int followersCount,
        int followingCount
) {
}