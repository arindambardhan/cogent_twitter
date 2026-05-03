package com.cogent.twitter.domain.factory;

import com.cogent.twitter.domain.model.Tweet;
import com.cogent.twitter.domain.model.Visibility;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Factory Pattern — constructs Tweet aggregates with generated ID and timestamp.
 */
public final class TweetFactory {

    private TweetFactory() { /* static utility, no instantiation */ }

    public static Tweet create(String authorId, String content, Visibility visibility) {
        return Tweet.builder()
                .id(UUID.randomUUID().toString())
                .authorId(authorId)
                .content(content)
                .visibility(visibility)
                .createdAt(LocalDateTime.now())
                .build();
    }
}