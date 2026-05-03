package com.cogent.twitter.application.strategy;

import com.cogent.twitter.domain.model.Tweet;

import java.util.Set;

/**
 * Strategy Pattern — encapsulates the visibility rule for a single tweet.
 *
 * Adding a new visibility type (e.g. CLOSE_FRIENDS) only requires a new
 * implementation registered in {@link TweetVisibilityStrategyFactory};
 * existing strategies and services remain untouched (Open/Closed Principle).
 */
@FunctionalInterface
public interface TweetVisibilityStrategy {

    /**
     * @param tweet              the tweet being evaluated
     * @param viewerUserId       the ID of the user attempting to view it
     * @param viewerFollowingIds the set of user IDs the viewer currently follows
     * @return {@code true} if the viewer is allowed to see this tweet
     */
    boolean canView(Tweet tweet, String viewerUserId, Set<String> viewerFollowingIds);
}