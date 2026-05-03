package com.cogent.twitter.presentation.controller;

import com.cogent.twitter.application.dto.response.ApiResponse;
import com.cogent.twitter.application.dto.response.UserResponse;
import com.cogent.twitter.application.service.FollowerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * Follow / unfollow endpoints.  All require authentication.
 *
 * POST   /api/follow/{username}               → follow a user
 * DELETE /api/follow/{username}               → unfollow a user
 * GET    /api/follow/{username}/followers     → list of people who follow {username}
 * GET    /api/follow/{username}/following     → list of people {username} follows
 */
@RestController
@RequestMapping("/api/follow")
@RequiredArgsConstructor
public class FollowerController {

    private final FollowerService followerService;

    @PostMapping("/{username}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> follow(
            @PathVariable String username,
            Principal principal) {

        followerService.follow(principal.getName(), username);
        return ResponseEntity.ok(ApiResponse.success("Now following @" + username + ".", null));
    }

    @DeleteMapping("/{username}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> unfollow(
            @PathVariable String username,
            Principal principal) {

        followerService.unfollow(principal.getName(), username);
        return ResponseEntity.ok(ApiResponse.success("Unfollowed @" + username + ".", null));
    }

    @GetMapping("/{username}/followers")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getFollowers(
            @PathVariable String username) {

        return ResponseEntity.ok(ApiResponse.success(followerService.getFollowers(username)));
    }

    @GetMapping("/{username}/following")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getFollowing(
            @PathVariable String username) {

        return ResponseEntity.ok(ApiResponse.success(followerService.getFollowing(username)));
    }
}