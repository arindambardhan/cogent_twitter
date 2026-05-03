package com.cogent.twitter.application.dto.response;

import com.cogent.twitter.domain.model.Visibility;

import java.time.LocalDateTime;

/**
 * Tweet read model — safe to expose over the API.
 */
public record TweetResponse(
        String        id,
        String        authorUsername,
        String        authorDisplayName,
        String        content,
        Visibility    visibility,
        LocalDateTime createdAt
) {}