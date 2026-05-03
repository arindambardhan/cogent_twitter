package com.cogent.twitter.application.dto.response;

import com.cogent.twitter.domain.model.Role;

import java.time.LocalDateTime;

public record UserResponse(
        String bio,
        String username,
        String displayName,
        int followersCount,
        int followingCount
) {
}