package com.cogent.twitter.application.service;

import com.cogent.twitter.application.dto.request.TweetRequest;
import com.cogent.twitter.application.dto.response.PagedResponse;
import com.cogent.twitter.application.dto.response.TweetResponse;
import com.cogent.twitter.application.strategy.TweetVisibilityStrategyFactory;
import com.cogent.twitter.domain.factory.TweetFactory;
import com.cogent.twitter.domain.model.Follower;
import com.cogent.twitter.domain.model.Tweet;
import com.cogent.twitter.domain.model.User;
import com.cogent.twitter.domain.repository.FollowerRepository;
import com.cogent.twitter.domain.repository.TweetRepository;
import com.cogent.twitter.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handles tweet creation and retrieval with visibility gatekeeping.
 *
 * Facade over TweetRepository, FollowerRepository, and the Strategy layer.
 */
@Service
@RequiredArgsConstructor
public class TweetService {

    private final TweetRepository                tweetRepository;
    private final UserRepository                 userRepository;
    private final FollowerRepository             followerRepository;
    private final TweetVisibilityStrategyFactory visibilityFactory;

    // -------------------------------------------------------------------------
    // Write
    // -------------------------------------------------------------------------

    public TweetResponse post(String authorUsername, TweetRequest request) {
        User author = loadUser(authorUsername);
        Tweet tweet = TweetFactory.create(author.getId(), request.getContent(), request.getVisibility());
        tweetRepository.save(tweet);
        return toResponse(tweet, author);
    }

    // -------------------------------------------------------------------------
    // Read — Feed (paginated, visibility-gated)
    // -------------------------------------------------------------------------

    /**
     * Returns tweets from users the viewer follows, plus their own tweets.
     * Visibility rules are evaluated per-tweet via the Strategy pattern.
     * All sorting and pagination is done in-memory (acceptable for MVP scale).
     */
    public PagedResponse<TweetResponse> getFeed(String viewerUsername, int page, int size) {
        User viewer = loadUser(viewerUsername);

        Set<String> followingIds = followerRepository.findByFollowerId(viewer.getId())
                .stream()
                .map(Follower::getFollowingId)
                .collect(Collectors.toSet());

        List<Tweet> visibleTweets = tweetRepository.findAll().stream()
                .filter(t -> isRelevant(t, viewer.getId(), followingIds))
                .filter(t -> visibilityFactory.canView(t, viewer.getId(), followingIds))
                .sorted(Comparator.comparing(Tweet::getCreatedAt).reversed())
                .toList();

        return paginate(visibleTweets, page, size, viewer);
    }

    // -------------------------------------------------------------------------
    // Read — User's tweets (public view)
    // -------------------------------------------------------------------------

    /**
     * Returns tweets for a specific author visible to the requesting viewer.
     * Supports pagination.
     */
    public PagedResponse<TweetResponse> getUserTweets(String targetUsername,
                                                       String viewerUsername,
                                                       int page,
                                                       int size) {
        User target = loadUser(targetUsername);
        User viewer = loadUser(viewerUsername);

        Set<String> viewerFollowingIds = followerRepository.findByFollowerId(viewer.getId())
                .stream()
                .map(Follower::getFollowingId)
                .collect(Collectors.toSet());

        List<Tweet> visibleTweets = tweetRepository.findByAuthorId(target.getId()).stream()
                .filter(t -> visibilityFactory.canView(t, viewer.getId(), viewerFollowingIds))
                .sorted(Comparator.comparing(Tweet::getCreatedAt).reversed())
                .toList();

        return paginate(visibleTweets, page, size, target);
    }

    // -------------------------------------------------------------------------
    // Admin — all tweets, no visibility gatekeeping
    // -------------------------------------------------------------------------

    public PagedResponse<TweetResponse> getAllTweets(int page, int size) {
        List<Tweet> all = tweetRepository.findAll().stream()
                .sorted(Comparator.comparing(Tweet::getCreatedAt).reversed())
                .toList();

        int start = page * size;
        int end   = Math.min(start + size, all.size());
        List<Tweet> slice = (start >= all.size()) ? List.of() : all.subList(start, end);

        List<TweetResponse> content = slice.stream()
                .map(t -> toResponse(t, loadUserById(t.getAuthorId())))
                .toList();

        return PagedResponse.<TweetResponse>builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(all.size())
                .totalPages((int) Math.ceil((double) all.size() / size))
                .last(end >= all.size())
                .build();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** A tweet is relevant if it belongs to the viewer or someone they follow. */
    private boolean isRelevant(Tweet tweet, String viewerId, Set<String> followingIds) {
        return tweet.getAuthorId().equals(viewerId) || followingIds.contains(tweet.getAuthorId());
    }

    private PagedResponse<TweetResponse> paginate(List<Tweet> tweets,
                                                    int page,
                                                    int size,
                                                    User authorHint) {
        int start = page * size;
        int end   = Math.min(start + size, tweets.size());
        List<Tweet> slice = (start >= tweets.size()) ? List.of() : tweets.subList(start, end);

        List<TweetResponse> content = slice.stream()
                .map(t -> toResponse(t, loadUserById(t.getAuthorId())))
                .toList();

        return PagedResponse.<TweetResponse>builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(tweets.size())
                .totalPages((int) Math.ceil((double) tweets.size() / size))
                .last(end >= tweets.size())
                .build();
    }

    private TweetResponse toResponse(Tweet tweet, User author) {
        return TweetResponse.builder()
                .id(tweet.getId())
                .authorUsername(author.getUsername())
                .authorDisplayName(author.getDisplayName())
                .content(tweet.getContent())
                .visibility(tweet.getVisibility())
                .createdAt(tweet.getCreatedAt())
                .build();
    }

    private User loadUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private User loadUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found for id: " + id));
    }
}