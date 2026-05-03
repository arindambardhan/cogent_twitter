package com.cogent.twitter.presentation.controller;

import com.cogent.twitter.application.dto.request.TweetRequest;
import com.cogent.twitter.application.dto.response.PagedResponse;
import com.cogent.twitter.application.dto.response.ResponseCode;
import com.cogent.twitter.application.dto.response.TweetResponse;
import com.cogent.twitter.application.service.TweetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * POST   /api/tweets                  — post a tweet
 * GET    /api/tweets/feed             — paginated feed (visibility-gated)
 * GET    /api/tweets/user/{username}  — a user's tweets visible to me
 */
@RestController
@RequestMapping("/api/tweets")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class TweetController {

    private final TweetService tweetService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseCode post(@Valid @RequestBody TweetRequest request, Principal principal) {
        return tweetService.post(principal.getName(), request);
    }

    @GetMapping("/feed")
    public PagedResponse<TweetResponse> getFeed(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size,
            Principal principal) {
        return tweetService.getFeed(principal.getName(), page, size);
    }

    @GetMapping("/user/{username}")
    public PagedResponse<TweetResponse> getUserTweets(
            @PathVariable String username,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size,
            Principal principal) {
        return tweetService.getUserTweets(username, principal.getName(), page, size);
    }
}
