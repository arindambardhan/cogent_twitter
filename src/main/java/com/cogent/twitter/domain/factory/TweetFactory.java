package com.cogent.twitter.domain.factory;

import com.cogent.twitter.domain.model.Tweet;
import com.cogent.twitter.domain.model.Visibility;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TweetFactory {

    public static Tweet create(String authorId, String content, Visibility visibility) {
        return Tweet.builder()
                .content(content)
                .authorId(authorId)
                .visibility(visibility)
                .createdAt(LocalDateTime.now())
                .id(UUID.randomUUID().toString())
                .build();
    }
}