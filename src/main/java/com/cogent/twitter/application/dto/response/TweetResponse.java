package com.cogent.twitter.application.dto.response;

import com.cogent.twitter.domain.model.Visibility;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Tweet read model — safe to expose over the API.
 */
@Data
@Builder
public class TweetResponse {
    private String        id;
    private String        authorUsername;
    private String        authorDisplayName;
    private String        content;
    private Visibility    visibility;
    private LocalDateTime createdAt;
}