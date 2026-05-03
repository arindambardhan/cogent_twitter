package com.cogent.twitter.domain.repository;

import com.cogent.twitter.domain.model.Tweet;

import java.util.List;
import java.util.Optional;

/**
 * Port for tweet persistence.
 */
public interface TweetRepository {

    Tweet save(Tweet tweet);

    Optional<Tweet> findById(String id);

    List<Tweet> findByAuthorId(String authorId);

    List<Tweet> findAll();
}