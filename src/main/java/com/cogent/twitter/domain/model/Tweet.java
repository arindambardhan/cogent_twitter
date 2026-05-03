package com.cogent.twitter.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * A tweet posted by a user.  Stored in tweets.xlsx.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tweet {

    private String        id;         // UUID
    private String        authorId;   // references User.id
    private String        content;    // max 280 chars
    private Visibility    visibility;
    private LocalDateTime createdAt;
}