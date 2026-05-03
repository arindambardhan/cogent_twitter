package com.cogent.twitter.application.strategy;

import com.cogent.twitter.domain.model.Tweet;
import com.cogent.twitter.domain.model.Visibility;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * Resolves the correct {@link TweetVisibilityStrategy} for a given
 * {@link Visibility} type and evaluates it.
 *
 * Concrete strategies are expressed as lambdas here for brevity.
 * They can be extracted into separate classes as the business logic grows.
 */
@Component
public class TweetVisibilityStrategyFactory {

    private final Map<Visibility, TweetVisibilityStrategy> strategies = Map.of(

            // PUBLIC tweets: anyone can view them
            Visibility.PUBLIC,
            (tweet, viewerId, following) -> true,

            // FOLLOWERS tweets: only the author and their followers can view
            Visibility.FOLLOWERS,
            (tweet, viewerId, following) ->
                    tweet.getAuthorId().equals(viewerId)
                    || following.contains(tweet.getAuthorId())
    );

    /**
     * Evaluates whether a viewer can see a tweet.
     * Authors always see their own tweets regardless of visibility setting.
     */
    public boolean canView(Tweet tweet, String viewerUserId, Set<String> viewerFollowingIds) {
        if (tweet.getAuthorId().equals(viewerUserId)) {
            return true; // authors always see their own content
        }
        TweetVisibilityStrategy strategy =
                strategies.getOrDefault(tweet.getVisibility(), (t, v, f) -> false);
        return strategy.canView(tweet, viewerUserId, viewerFollowingIds);
    }
}