package com.cogent.twitter.presentation.controller;

import com.cogent.twitter.application.dto.response.ResponseCode;
import com.cogent.twitter.application.dto.response.UserResponse;
import com.cogent.twitter.application.service.FollowerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * POST   /api/follow/{username}               — follow a user
 * DELETE /api/follow/{username}               — unfollow a user
 * GET    /api/follow/{username}/followers     — people who follow {username}
 * GET    /api/follow/{username}/following     — people {username} follows
 */
@RestController
@RequestMapping("/api/follow")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class FollowerController {

    private final FollowerService followerService;

    @PostMapping("/{username}")
    public ResponseCode follow(@PathVariable String username, Principal principal) {
        return followerService.follow(principal.getName(), username);
    }

    @DeleteMapping("/{username}")
    public ResponseCode unfollow(@PathVariable String username, Principal principal) {
        return followerService.unfollow(principal.getName(), username);
    }

    @GetMapping("/{username}/followers")
    public List<UserResponse> getFollowers(@PathVariable String username) {
        return followerService.getFollowers(username);
    }

    @GetMapping("/{username}/following")
    public List<UserResponse> getFollowing(@PathVariable String username) {
        return followerService.getFollowing(username);
    }
}
