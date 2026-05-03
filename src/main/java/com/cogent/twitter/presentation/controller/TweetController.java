package com.cogent.twitter.presentation.controller;

import com.cogent.twitter.application.dto.request.TweetRequest;
import com.cogent.twitter.application.dto.response.ApiResponse;
import com.cogent.twitter.application.dto.response.PagedResponse;
import com.cogent.twitter.application.dto.response.TweetResponse;
import com.cogent.twitter.application.service.TweetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Tweet endpoints.  All require authentication.
 *
 * POST   /api/tweets                      → post a tweet
 * GET    /api/tweets/feed                 → paginated feed (visibility-gated)
 * GET    /api/tweets/user/{username}      → a user's tweets visible to me
 */
@RestController
@RequestMapping("/api/tweets")
@RequiredArgsConstructor
public class TweetController {

    private final TweetService tweetService;

    /**
     * Post a tweet.  Requires USER or ADMIN role.
     *
     * Request body:
     * {
     *   "content":    "Hello world!",
     *   "visibility": "PUBLIC"         // PUBLIC | FOLLOWERS
     * }
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<TweetResponse>> post(
            @Valid @RequestBody TweetRequest request,
            Principal principal) {

        TweetResponse tweet = tweetService.post(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tweet posted.", tweet));
    }

    /**
     * Paginated home feed.
     * Only includes tweets from accounts the viewer follows, plus their own.
     * Visibility rules applied per tweet.
     *
     * Query params:
     *   page (default 0)
     *   size (default 10)
     */
    @GetMapping("/feed")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<TweetResponse>>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Principal principal) {

        PagedResponse<TweetResponse> feed = tweetService.getFeed(principal.getName(), page, size);
        return ResponseEntity.ok(ApiResponse.success(feed));
    }

    /**
     * Get a specific user's tweets visible to the authenticated viewer.
     */
    @GetMapping("/user/{username}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<TweetResponse>>> getUserTweets(
            @PathVariable String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Principal principal) {

        PagedResponse<TweetResponse> tweets =
                tweetService.getUserTweets(username, principal.getName(), page, size);
        return ResponseEntity.ok(ApiResponse.success(tweets));
    }
}