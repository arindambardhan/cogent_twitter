package com.cogent.twitter.domain.model;

/**
 * Controls who can see a tweet.
 * PUBLIC  — visible to everyone.
 * FOLLOWERS — visible only to approved followers.
 */
public enum Visibility {
    PUBLIC,
    FOLLOWERS
}