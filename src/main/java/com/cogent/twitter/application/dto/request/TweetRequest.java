package com.cogent.twitter.application.dto.request;

import com.cogent.twitter.domain.model.Visibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Payload for creating a new tweet.
 */
@Data
public class TweetRequest {

    @NotBlank(message = "Tweet content cannot be blank")
    @Size(max = 280, message = "Tweet must not exceed 280 characters")
    private String content;

    @NotNull(message = "Visibility must be specified (PUBLIC or FOLLOWERS)")
    private Visibility visibility;
}